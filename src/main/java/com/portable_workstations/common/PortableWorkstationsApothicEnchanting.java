package com.portable_workstations.common;

import dev.shadowsoffire.apothic_enchanting.library.EnchLibraryContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class PortableWorkstationsApothicEnchanting {
    private PortableWorkstationsApothicEnchanting() {
    }

    public static void open(ServerPlayer player, WorkstationType type, PortableWorkstationsData.WorkstationEntry entry) {
        BlockPos virtualPos = PortableWorkstationsVirtualTiles.virtualPosition(type);
        if (virtualPos == null) {
            return;
        }

        Component title = Component.translatable(type.defaultBlock().getDescriptionId());
        SimpleMenuProvider provider = new SimpleMenuProvider((id, inventory, ignored) -> {
            BlockEntity tile = PortableWorkstationsVirtualTiles.createVirtualTile(type, virtualPos, player.serverLevel(), entry.blockEntityData());
            return PortableWorkstationsVirtualTiles.withVirtualTile(tile, () -> new PortableLibraryMenu(id, inventory, virtualPos));
        }, title);

        player.openMenu(provider, virtualPos);
    }

    private static final class PortableLibraryMenu extends EnchLibraryContainer {
        private PortableLibraryMenu(int id, Inventory inventory, BlockPos pos) {
            super(id, inventory, pos);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
