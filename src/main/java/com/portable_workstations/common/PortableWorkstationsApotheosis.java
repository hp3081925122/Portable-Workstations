package com.portable_workstations.common;

import com.portable_workstations.network.PortableWorkstationsNetwork;
import dev.shadowsoffire.apotheosis.adventure.Adventure;
import dev.shadowsoffire.apotheosis.adventure.affix.augmenting.AugmentingMenu;
import dev.shadowsoffire.apotheosis.adventure.affix.augmenting.AugmentingTableTile;
import dev.shadowsoffire.apotheosis.adventure.affix.reforging.ReforgingMenu;
import dev.shadowsoffire.apotheosis.adventure.affix.reforging.ReforgingTableTile;
import dev.shadowsoffire.apotheosis.adventure.affix.salvaging.SalvagingMenu;
import dev.shadowsoffire.apotheosis.adventure.affix.salvaging.SalvagingTableTile;
import dev.shadowsoffire.apotheosis.adventure.socket.gem.cutting.GemCuttingMenu;
import dev.shadowsoffire.apotheosis.ench.Ench;
import dev.shadowsoffire.apotheosis.ench.library.EnchLibraryContainer;
import dev.shadowsoffire.apotheosis.ench.library.EnchLibraryTile;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkHooks;

import java.util.EnumMap;
import java.util.Map;

public final class PortableWorkstationsApotheosis {
    private static final ThreadLocal<BlockEntity> VIRTUAL_TILE = new ThreadLocal<>();
    private static final Map<WorkstationType, ItemStack> CLIENT_STACKS = new EnumMap<>(WorkstationType.class);

    private PortableWorkstationsApotheosis() {
    }

    public static void open(ServerPlayer player, WorkstationType type, PortableWorkstationsData.WorkstationEntry entry) {
        BlockPos virtualPos = virtualPosition(type);
        if (virtualPos == null) {
            return;
        }

        SimpleMenuProvider provider = new SimpleMenuProvider((id, inventory, ignored) -> {
            BlockEntity tile = createVirtualTile(type, virtualPos, player.level(), entry.displayStack());
            VIRTUAL_TILE.set(tile);
            try {
                return createMenu(id, inventory, type, virtualPos, player);
            } finally {
                VIRTUAL_TILE.remove();
            }
        }, Component.translatable("screen.portable_workstations.apotheosis"));

        if (type == WorkstationType.APOTHEOSIS_GEM_CUTTING_TABLE) {
            NetworkHooks.openScreen(player, provider);
        } else {
            NetworkHooks.openScreen(player, provider, virtualPos);
        }
    }

    public static BlockEntity consumeVirtualTile(MenuType<?> menuType, BlockPos pos, Level level) {
        BlockEntity tile = VIRTUAL_TILE.get();
        if (tile != null) {
            VIRTUAL_TILE.remove();
            return tile;
        }
        if (!level.isClientSide) {
            return null;
        }
        WorkstationType type = typeAtVirtualPosition(pos);
        return type == null ? null : createVirtualTile(type, pos, level, CLIENT_STACKS.get(type));
    }

    public static boolean isVirtualPosition(BlockPos pos) {
        return typeAtVirtualPosition(pos) != null;
    }

    public static WorkstationType virtualType(BlockPos pos) {
        return typeAtVirtualPosition(pos);
    }

    public static void clearClientStacks() {
        CLIENT_STACKS.clear();
    }

    public static void setClientStack(WorkstationType type, ItemStack stack) {
        if (type.isApotheosis()) {
            CLIENT_STACKS.put(type, stack.copyWithCount(1));
        }
    }

    public static ItemStack clientStack(WorkstationType type) {
        return CLIENT_STACKS.getOrDefault(type, ItemStack.EMPTY);
    }

    public static void onContainerClosed(ServerPlayer player, AbstractContainerMenu menu) {
        if (!(menu instanceof PortableWorkstationsMenuAccess menuAccess)) {
            return;
        }
        WorkstationType type = typeAtVirtualPosition(menuAccess.portableWorkstations$getPos());
        if (type == null) {
            return;
        }
        BlockEntity tile = menuAccess.portableWorkstations$getTile();
        if (tile == null) {
            return;
        }
        saveTileToPlayer(player, type, tile);
    }

    public static void libraryChanged(EnchLibraryTile tile) {
        if (!(tile.getLevel() instanceof ServerLevel level)) {
            return;
        }

        WorkstationType type = typeAtVirtualPosition(tile.getBlockPos());
        if (type == null) {
            return;
        }

        for (ServerPlayer player : level.players()) {
            if (!(player.containerMenu instanceof EnchLibraryContainer menu)) {
                continue;
            }
            PortableWorkstationsMenuAccess menuAccess = (PortableWorkstationsMenuAccess) menu;
            if (menuAccess.portableWorkstations$getTile() != tile) {
                continue;
            }
            saveTileToPlayer(player, type, tile);
        }
    }

    private static void saveTileToPlayer(ServerPlayer player, WorkstationType type, BlockEntity tile) {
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

    private static AbstractContainerMenu createMenu(int id, Inventory inventory, WorkstationType type, BlockPos pos, ServerPlayer player) {
        return switch (type) {
            case APOTHEOSIS_SIMPLE_REFORGING_TABLE, APOTHEOSIS_REFORGING_TABLE -> new PortableReforgingMenu(id, inventory, pos);
            case APOTHEOSIS_SALVAGING_TABLE -> new PortableSalvagingMenu(id, inventory, pos);
            case APOTHEOSIS_GEM_CUTTING_TABLE -> new PortableGemCuttingMenu(id, inventory, ContainerLevelAccess.create(player.level(), player.blockPosition()));
            case APOTHEOSIS_AUGMENTING_TABLE -> new PortableAugmentingMenu(id, inventory, pos);
            case APOTHEOSIS_LIBRARY, APOTHEOSIS_ENDER_LIBRARY -> new PortableLibraryMenu(id, inventory, pos);
            default -> null;
        };
    }

    private static BlockEntity createVirtualTile(WorkstationType type, BlockPos pos, Level level, ItemStack source) {
        BlockEntity tile;
        switch (type) {
            case APOTHEOSIS_SIMPLE_REFORGING_TABLE -> tile = new ReforgingTableTile(pos, Adventure.Blocks.SIMPLE_REFORGING_TABLE.get().defaultBlockState());
            case APOTHEOSIS_REFORGING_TABLE -> tile = new ReforgingTableTile(pos, Adventure.Blocks.REFORGING_TABLE.get().defaultBlockState());
            case APOTHEOSIS_SALVAGING_TABLE -> tile = new SalvagingTableTile(pos, Adventure.Blocks.SALVAGING_TABLE.get().defaultBlockState());
            case APOTHEOSIS_AUGMENTING_TABLE -> tile = new AugmentingTableTile(pos, Adventure.Blocks.AUGMENTING_TABLE.get().defaultBlockState());
            case APOTHEOSIS_LIBRARY -> tile = new EnchLibraryTile.BasicLibraryTile(pos, Ench.Blocks.LIBRARY.get().defaultBlockState());
            case APOTHEOSIS_ENDER_LIBRARY -> tile = new EnchLibraryTile.EnderLibraryTile(pos, Ench.Blocks.ENDER_LIBRARY.get().defaultBlockState());
            default -> {
                return null;
            }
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
            case APOTHEOSIS_SIMPLE_REFORGING_TABLE -> new BlockPos(-1, -65, 0);
            case APOTHEOSIS_REFORGING_TABLE -> new BlockPos(-2, -65, 0);
            case APOTHEOSIS_SALVAGING_TABLE -> new BlockPos(-3, -65, 0);
            case APOTHEOSIS_GEM_CUTTING_TABLE -> new BlockPos(-4, -65, 0);
            case APOTHEOSIS_AUGMENTING_TABLE -> new BlockPos(-5, -65, 0);
            case APOTHEOSIS_LIBRARY -> new BlockPos(-6, -65, 0);
            case APOTHEOSIS_ENDER_LIBRARY -> new BlockPos(-7, -65, 0);
            default -> null;
        };
    }

    private static WorkstationType typeAtVirtualPosition(BlockPos pos) {
        if (pos.getY() != -65 || pos.getZ() != 0) {
            return null;
        }
        return switch (pos.getX()) {
            case -1 -> WorkstationType.APOTHEOSIS_SIMPLE_REFORGING_TABLE;
            case -2 -> WorkstationType.APOTHEOSIS_REFORGING_TABLE;
            case -3 -> WorkstationType.APOTHEOSIS_SALVAGING_TABLE;
            case -4 -> WorkstationType.APOTHEOSIS_GEM_CUTTING_TABLE;
            case -5 -> WorkstationType.APOTHEOSIS_AUGMENTING_TABLE;
            case -6 -> WorkstationType.APOTHEOSIS_LIBRARY;
            case -7 -> WorkstationType.APOTHEOSIS_ENDER_LIBRARY;
            default -> null;
        };
    }

    private static final class PortableReforgingMenu extends ReforgingMenu {
        private PortableReforgingMenu(int id, Inventory inventory, BlockPos pos) {
            super(id, inventory, pos);
        }

        @Override
        public boolean stillValid(net.minecraft.world.entity.player.Player player) {
            return true;
        }
    }

    private static final class PortableSalvagingMenu extends SalvagingMenu {
        private PortableSalvagingMenu(int id, Inventory inventory, BlockPos pos) {
            super(id, inventory, pos);
        }

        @Override
        public boolean stillValid(net.minecraft.world.entity.player.Player player) {
            return true;
        }
    }

    private static final class PortableGemCuttingMenu extends GemCuttingMenu {
        private PortableGemCuttingMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(net.minecraft.world.entity.player.Player player) {
            return true;
        }
    }

    private static final class PortableAugmentingMenu extends AugmentingMenu {
        private PortableAugmentingMenu(int id, Inventory inventory, BlockPos pos) {
            super(id, inventory, pos);
        }

        @Override
        public boolean stillValid(net.minecraft.world.entity.player.Player player) {
            return true;
        }
    }

    private static final class PortableLibraryMenu extends EnchLibraryContainer {
        private PortableLibraryMenu(int id, Inventory inventory, BlockPos pos) {
            super(id, inventory, pos);
        }

        @Override
        public boolean stillValid(net.minecraft.world.entity.player.Player player) {
            return true;
        }
    }
}
