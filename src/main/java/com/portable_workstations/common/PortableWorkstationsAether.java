package com.portable_workstations.common;

import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.blockentity.AbstractAetherFurnaceBlockEntity;
import com.aetherteam.aether.blockentity.AetherBlockEntityTypes;
import com.aetherteam.aether.blockentity.AltarBlockEntity;
import com.aetherteam.aether.blockentity.FreezerBlockEntity;
import com.aetherteam.aether.blockentity.IncubatorBlockEntity;
import com.aetherteam.aether.capability.AetherCapabilities;
import com.aetherteam.aether.capability.time.AetherTime;
import com.aetherteam.aether.command.SunAltarWhitelist;
import com.aetherteam.aether.inventory.menu.AltarMenu;
import com.aetherteam.aether.inventory.menu.FreezerMenu;
import com.aetherteam.aether.inventory.menu.IncubatorMenu;
import com.aetherteam.aether.network.AetherPacketHandler;
import com.aetherteam.aether.network.packet.clientbound.OpenSunAltarPacket;
import com.aetherteam.nitrogen.network.PacketRelay;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * 天境（The Aether）工作方块便携兼容：
 * 覆盖祭坛、冷冻机、孵化器的后台 tick / 持久化 / 打开界面，以及太阳祭坛的权限与维度校验打开流程。
 */
public final class PortableWorkstationsAether {
    private PortableWorkstationsAether() {
    }

    public static Object createFromStack(WorkstationType type, ItemStack source, ServerLevel level) {
        BlockEntity entity = createEmptyEntity(type);
        if (entity == null) {
            return null;
        }
        entity.setLevel(level);
        CompoundTag blockEntityTag = BlockItem.getBlockEntityData(source);
        if (blockEntityTag != null) {
            entity.load(blockEntityTag);
        }
        return entity;
    }

    public static Object createFromTag(WorkstationType type, CompoundTag tag) {
        BlockEntity entity = createEmptyEntity(type);
        if (entity == null) {
            return null;
        }
        if (tag != null && !tag.isEmpty()) {
            entity.load(tag);
        }
        return entity;
    }

    public static CompoundTag saveEntity(Object entity) {
        if (entity instanceof BlockEntity blockEntity) {
            return blockEntity.saveWithoutMetadata();
        }
        return new CompoundTag();
    }

    public static void writeToStack(WorkstationType type, Object entity, ItemStack result, ServerLevel level) {
        result.removeTagKey("BlockEntityTag");
        if (!(entity instanceof BlockEntity blockEntity)) {
            return;
        }
        blockEntity.setLevel(level);
        if (!hasPersistentState(blockEntity)) {
            return;
        }
        BlockEntityType<?> blockEntityType = blockEntityType(type);
        if (blockEntityType != null) {
            BlockItem.setBlockEntityData(result, blockEntityType, blockEntity.saveWithoutMetadata());
        }
    }

    public static void tick(ServerPlayer player, PortableWorkstationsData data) {
        ServerLevel level = player.serverLevel();
        BlockPos playerPos = player.blockPosition();
        for (PortableWorkstationsData.WorkstationEntry entry : data.entries()) {
            WorkstationType type = entry.type();
            if (!type.isAetherTicking()) {
                continue;
            }
            BlockEntity entity = ensureEntity(entry, level);
            if (entity == null) {
                continue;
            }
            entity.setLevel(level);
            BlockState defaultState = type.defaultBlock().defaultBlockState();
            if (entity instanceof PortableAltarBlockEntity altar) {
                if (shouldTickFurnace(altar)) {
                    AbstractAetherFurnaceBlockEntity.serverTick(level, playerPos, defaultState, altar);
                }
            } else if (entity instanceof PortableFreezerBlockEntity freezer) {
                if (shouldTickFurnace(freezer)) {
                    AbstractAetherFurnaceBlockEntity.serverTick(level, playerPos, defaultState, freezer);
                }
            } else if (entity instanceof PortableIncubatorBlockEntity incubator) {
                // 动态同步玩家坐标与归属玩家，确保孵化完成时在玩家位置生成实体并触发进度
                incubator.setPortablePos(playerPos);
                incubator.setPlayer(player);
                if (shouldTickIncubator(incubator)) {
                    IncubatorBlockEntity.serverTick(level, playerPos, defaultState, incubator);
                }
            }
        }
    }

    public static void open(ServerPlayer player, WorkstationType type, PortableWorkstationsData.WorkstationEntry entry) {
        ServerLevel level = player.serverLevel();
        if (type == WorkstationType.AETHER_SUN_ALTAR) {
            openSunAltar(player, entry);
            return;
        }
        BlockEntity entity = ensureEntity(entry, level);
        if (entity == null) {
            return;
        }
        entity.setLevel(level);
        Component title = resolveTitle(entry, type);
        if (entity instanceof PortableAltarBlockEntity altar) {
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, ignored) -> new AltarMenu(id, inventory, altar, altar.portableDataAccess()),
                    title
            ));
        } else if (entity instanceof PortableFreezerBlockEntity freezer) {
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, ignored) -> new FreezerMenu(id, inventory, freezer, freezer.portableDataAccess()),
                    title
            ));
        } else if (entity instanceof PortableIncubatorBlockEntity incubator) {
            incubator.setPortablePos(player.blockPosition());
            incubator.setPlayer(player);
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, ignored) -> new IncubatorMenu(id, inventory, incubator, incubator.portableDataAccess()),
                    title
            ));
        }
    }

    private static void openSunAltar(ServerPlayer player, PortableWorkstationsData.WorkstationEntry entry) {
        ServerLevel level = player.serverLevel();
        // 严格复用天境太阳祭坛的白名单、维度与永恒白昼校验，避免绕过原模组限制
        if (AetherConfig.SERVER.sun_altar_whitelist.get()
                && !player.hasPermissions(4)
                && !SunAltarWhitelist.INSTANCE.isWhiteListed(player.getGameProfile())) {
            player.displayClientMessage(Component.translatable("aether.sun_altar.no_permission"), true);
            return;
        }
        if (!AetherConfig.SERVER.sun_altar_dimensions.get().contains(level.dimension().location().toString())) {
            player.displayClientMessage(Component.translatable("aether.sun_altar.no_power"), true);
            return;
        }
        Optional<AetherTime> aetherTime = level.getCapability(AetherCapabilities.AETHER_TIME_CAPABILITY).resolve();
        int timeScale;
        if (aetherTime.isPresent()) {
            if (aetherTime.get().getEternalDay()) {
                player.displayClientMessage(Component.translatable("aether.sun_altar.in_control"), true);
                return;
            }
            timeScale = 72000;
        } else {
            timeScale = 24000;
        }
        Component title = entry.displayStack().hasCustomHoverName()
                ? entry.displayStack().getHoverName()
                : Component.translatable("menu.aether.sun_altar");
        PacketRelay.sendToPlayer(AetherPacketHandler.INSTANCE, new OpenSunAltarPacket(title, timeScale), player);
    }

    private static BlockEntity ensureEntity(PortableWorkstationsData.WorkstationEntry entry, ServerLevel level) {
        if (entry.aetherBlockEntity() instanceof BlockEntity existing) {
            return existing;
        }
        BlockEntity created = createEmptyEntity(entry.type());
        if (created == null) {
            return null;
        }
        created.setLevel(level);
        if (entry.aetherTag() != null && !entry.aetherTag().isEmpty()) {
            created.load(entry.aetherTag());
            entry.setAetherTag(null);
        }
        entry.setAetherBlockEntity(created);
        return created;
    }

    private static BlockEntity createEmptyEntity(WorkstationType type) {
        Block block = type.defaultBlock();
        BlockState state = block.defaultBlockState();
        return switch (type) {
            case AETHER_ALTAR -> new PortableAltarBlockEntity(BlockPos.ZERO, state);
            case AETHER_FREEZER -> new PortableFreezerBlockEntity(BlockPos.ZERO, state);
            case AETHER_INCUBATOR -> new PortableIncubatorBlockEntity(BlockPos.ZERO, state);
            default -> null;
        };
    }

    private static BlockEntityType<?> blockEntityType(WorkstationType type) {
        return switch (type) {
            case AETHER_ALTAR -> AetherBlockEntityTypes.ALTAR.get();
            case AETHER_FREEZER -> AetherBlockEntityTypes.FREEZER.get();
            case AETHER_INCUBATOR -> AetherBlockEntityTypes.INCUBATOR.get();
            default -> null;
        };
    }

    private static Component resolveTitle(PortableWorkstationsData.WorkstationEntry entry, WorkstationType type) {
        if (entry.displayStack().hasCustomHoverName()) {
            return entry.displayStack().getHoverName();
        }
        return switch (type) {
            case AETHER_ALTAR -> Component.translatable("menu.aether.altar");
            case AETHER_FREEZER -> Component.translatable("menu.aether.freezer");
            case AETHER_INCUBATOR -> Component.translatable("menu.aether.incubator");
            default -> entry.displayStack().getHoverName();
        };
    }

    private static boolean shouldTickFurnace(PortableAetherFurnaceAccess furnace) {
        AbstractAetherFurnaceBlockEntity entity = furnace.furnaceEntity();
        return !entity.getItem(0).isEmpty()
                || !entity.getItem(1).isEmpty()
                || furnace.portableDataAccess().get(0) > 0
                || furnace.portableDataAccess().get(2) > 0;
    }

    private static boolean shouldTickIncubator(PortableIncubatorBlockEntity incubator) {
        return !incubator.getItem(0).isEmpty()
                || !incubator.getItem(1).isEmpty()
                || incubator.portableDataAccess().get(0) > 0
                || incubator.portableDataAccess().get(2) > 0;
    }

    private static boolean hasPersistentState(BlockEntity entity) {
        if (entity instanceof PortableAetherFurnaceAccess furnace) {
            AbstractAetherFurnaceBlockEntity be = furnace.furnaceEntity();
            return !be.getItem(0).isEmpty()
                    || !be.getItem(1).isEmpty()
                    || !be.getItem(2).isEmpty()
                    || furnace.portableDataAccess().get(0) > 0
                    || furnace.portableDataAccess().get(2) > 0;
        }
        if (entity instanceof PortableIncubatorBlockEntity incubator) {
            return !incubator.getItem(0).isEmpty()
                    || !incubator.getItem(1).isEmpty()
                    || incubator.portableDataAccess().get(0) > 0
                    || incubator.portableDataAccess().get(2) > 0;
        }
        return false;
    }

    private interface PortableAetherFurnaceAccess {
        AbstractAetherFurnaceBlockEntity furnaceEntity();

        ContainerData portableDataAccess();
    }

    private static final class PortableAltarBlockEntity extends AltarBlockEntity implements PortableAetherMarker, PortableAetherFurnaceAccess {
        private PortableAltarBlockEntity(BlockPos pos, BlockState state) {
            super(pos, state);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void setChanged() {
        }

        @Override
        public AbstractAetherFurnaceBlockEntity furnaceEntity() {
            return this;
        }

        @Override
        public ContainerData portableDataAccess() {
            return this.dataAccess;
        }
    }

    private static final class PortableFreezerBlockEntity extends FreezerBlockEntity implements PortableAetherMarker, PortableAetherFurnaceAccess {
        private PortableFreezerBlockEntity(BlockPos pos, BlockState state) {
            super(pos, state);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void setChanged() {
        }

        @Override
        public AbstractAetherFurnaceBlockEntity furnaceEntity() {
            return this;
        }

        @Override
        public ContainerData portableDataAccess() {
            return this.dataAccess;
        }
    }

    private static final class PortableIncubatorBlockEntity extends IncubatorBlockEntity implements PortableAetherMarker {
        private BlockPos portablePos = BlockPos.ZERO;

        private PortableIncubatorBlockEntity(BlockPos pos, BlockState state) {
            super(pos, state);
        }

        private void setPortablePos(BlockPos pos) {
            this.portablePos = pos;
        }

        @Override
        public BlockPos getBlockPos() {
            return this.portablePos;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void setChanged() {
        }

        private ContainerData portableDataAccess() {
            return this.dataAccess;
        }
    }
}
