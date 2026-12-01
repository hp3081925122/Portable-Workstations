package com.portable_workstations.common;

import dev.shadowsoffire.apotheosis.affix.augmenting.AugmentingMenu;
import dev.shadowsoffire.apotheosis.affix.reforging.ReforgingMenu;
import dev.shadowsoffire.apotheosis.affix.salvaging.SalvagingMenu;
import dev.shadowsoffire.apotheosis.socket.gem.cutting.GemCuttingMenu;
import dev.shadowsoffire.apotheosis.socket.gem.storage.GemCaseMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class PortableWorkstationsApotheosis {
    private PortableWorkstationsApotheosis() {
    }

    public static void open(ServerPlayer player, WorkstationType type, PortableWorkstationsData.WorkstationEntry entry) {
        BlockPos virtualPos = PortableWorkstationsVirtualTiles.virtualPosition(type);
        if (virtualPos == null) {
            return;
        }

        Component title = Component.translatable(type.defaultBlock().getDescriptionId());
        SimpleMenuProvider provider = new SimpleMenuProvider((id, inventory, ignored) -> {
            if (type == WorkstationType.APOTHEOSIS_GEM_CUTTING_TABLE) {
                return new PortableGemCuttingMenu(id, inventory, ContainerLevelAccess.create(player.level(), player.blockPosition()));
            }
            BlockEntity tile = PortableWorkstationsVirtualTiles.createVirtualTile(type, virtualPos, player.serverLevel(), entry.blockEntityData());
            return PortableWorkstationsVirtualTiles.withVirtualTile(tile, () -> createMenu(id, inventory, type, virtualPos));
        }, title);

        if (type == WorkstationType.APOTHEOSIS_GEM_CUTTING_TABLE) {
            player.openMenu(provider);
        } else {
            player.openMenu(provider, virtualPos);
        }
    }

    private static AbstractContainerMenu createMenu(int id, Inventory inventory, WorkstationType type, BlockPos pos) {
        return switch (type) {
            case APOTHEOSIS_SIMPLE_REFORGING_TABLE, APOTHEOSIS_REFORGING_TABLE -> new PortableReforgingMenu(id, inventory, pos);
            case APOTHEOSIS_SALVAGING_TABLE -> new PortableSalvagingMenu(id, inventory, pos);
            case APOTHEOSIS_AUGMENTING_TABLE -> new PortableAugmentingMenu(id, inventory, pos);
            case APOTHEOSIS_GEM_CASE, APOTHEOSIS_ENDER_GEM_CASE -> new PortableGemCaseMenu(id, inventory, pos);
            default -> null;
        };
    }

    private static final class PortableReforgingMenu extends ReforgingMenu {
        private PortableReforgingMenu(int id, Inventory inventory, BlockPos pos) {
            super(id, inventory, pos);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class PortableSalvagingMenu extends SalvagingMenu {
        private PortableSalvagingMenu(int id, Inventory inventory, BlockPos pos) {
            super(id, inventory, pos);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class PortableGemCuttingMenu extends GemCuttingMenu {
        private PortableGemCuttingMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class PortableAugmentingMenu extends AugmentingMenu {
        private PortableAugmentingMenu(int id, Inventory inventory, BlockPos pos) {
            super(id, inventory, pos);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class PortableGemCaseMenu extends GemCaseMenu {
        private PortableGemCaseMenu(int id, Inventory inventory, BlockPos pos) {
            super(id, inventory, pos);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
