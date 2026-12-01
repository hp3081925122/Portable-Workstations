package com.portable_workstations.common;

import com.portable_workstations.network.PortableWorkstationsNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkHooks;
import slimeknights.mantle.inventory.BaseContainerMenu;

import java.util.EnumMap;
import java.util.Map;

public final class PortableWorkstationsTinkers {
    private static final Map<WorkstationType, ItemStack> CLIENT_STACKS = new EnumMap<>(WorkstationType.class);

    private PortableWorkstationsTinkers() {
    }

    public static void open(ServerPlayer player, WorkstationType type, PortableWorkstationsData.WorkstationEntry entry) {
        BlockPos virtualPos = virtualPosition(type);
        if (virtualPos == null) {
            return;
        }
        BlockEntity tile = createVirtualTile(type, virtualPos, player.serverLevel(), entry.displayStack());
        if (tile instanceof MenuProvider provider) {
            NetworkHooks.openScreen(player, provider, virtualPos);
        }
    }

    public static BlockEntity createClientTile(BlockPos pos, Level level) {
        WorkstationType type = typeAtVirtualPosition(pos);
        if (type == null || level == null) {
            return null;
        }
        return createVirtualTile(type, pos, level, CLIENT_STACKS.get(type));
    }

    public static boolean isVirtualPosition(BlockPos pos) {
        return typeAtVirtualPosition(pos) != null;
    }

    public static void clearClientStacks() {
        CLIENT_STACKS.clear();
    }

    public static void setClientStack(WorkstationType type, ItemStack stack) {
        if (type.isTinkersConstruct()) {
            CLIENT_STACKS.put(type, stack.copyWithCount(1));
        }
    }

    public static void onContainerClosed(ServerPlayer player, AbstractContainerMenu menu) {
        if (!(menu instanceof BaseContainerMenu<?> baseMenu)) {
            return;
        }
        BlockEntity tile = baseMenu.getTile();
        if (tile == null) {
            return;
        }
        WorkstationType type = typeAtVirtualPosition(tile.getBlockPos());
        if (type == null) {
            return;
        }
        player.getCapability(PortableWorkstationsCapability.DATA).ifPresent(data -> {
            PortableWorkstationsData.WorkstationEntry entry = data.entry(type);
            if (entry == null) {
                return;
            }
            CompoundTag state = tile.saveWithoutMetadata();
            if (state.isEmpty()) {
                entry.displayStack().removeTagKey("BlockEntityTag");
            } else {
                entry.displayStack().getOrCreateTag().put("BlockEntityTag", state);
            }
            PortableWorkstationsNetwork.sync(player);
        });
    }

    private static BlockEntity createVirtualTile(WorkstationType type, BlockPos pos, Level level, ItemStack source) {
        Block block = type.defaultBlock();
        if (!(block instanceof EntityBlock entityBlock)) {
            return null;
        }
        BlockEntity tile = entityBlock.newBlockEntity(pos, block.defaultBlockState());
        if (tile == null) {
            return null;
        }
        tile.setLevel(level);
        if (source != null && !source.isEmpty()) {
            CompoundTag state = BlockItem.getBlockEntityData(source);
            if (state != null) {
                tile.load(state);
            }
        }
        return tile;
    }

    private static BlockPos virtualPosition(WorkstationType type) {
        return switch (type) {
            case TCONSTRUCT_CRAFTING_STATION -> new BlockPos(-20, -65, 0);
            case TCONSTRUCT_TINKER_STATION -> new BlockPos(-21, -65, 0);
            case TCONSTRUCT_PART_BUILDER -> new BlockPos(-22, -65, 0);
            case TCONSTRUCT_MODIFIER_WORKTABLE -> new BlockPos(-23, -65, 0);
            case TCONSTRUCT_TINKERS_ANVIL -> new BlockPos(-24, -65, 0);
            case TCONSTRUCT_SCORCHED_ANVIL -> new BlockPos(-25, -65, 0);
            case TCONSTRUCT_TINKERS_CHEST -> new BlockPos(-26, -65, 0);
            case TCONSTRUCT_PART_CHEST -> new BlockPos(-27, -65, 0);
            case TCONSTRUCT_CAST_CHEST -> new BlockPos(-28, -65, 0);
            default -> null;
        };
    }

    private static WorkstationType typeAtVirtualPosition(BlockPos pos) {
        if (pos == null || pos.getY() != -65 || pos.getZ() != 0) {
            return null;
        }
        return switch (pos.getX()) {
            case -20 -> WorkstationType.TCONSTRUCT_CRAFTING_STATION;
            case -21 -> WorkstationType.TCONSTRUCT_TINKER_STATION;
            case -22 -> WorkstationType.TCONSTRUCT_PART_BUILDER;
            case -23 -> WorkstationType.TCONSTRUCT_MODIFIER_WORKTABLE;
            case -24 -> WorkstationType.TCONSTRUCT_TINKERS_ANVIL;
            case -25 -> WorkstationType.TCONSTRUCT_SCORCHED_ANVIL;
            case -26 -> WorkstationType.TCONSTRUCT_TINKERS_CHEST;
            case -27 -> WorkstationType.TCONSTRUCT_PART_CHEST;
            case -28 -> WorkstationType.TCONSTRUCT_CAST_CHEST;
            default -> null;
        };
    }
}
