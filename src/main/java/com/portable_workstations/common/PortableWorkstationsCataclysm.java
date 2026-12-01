package com.portable_workstations.common;

import com.github.L_Ender.cataclysm.inventory.WeaponfusionMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;

public final class PortableWorkstationsCataclysm {
    private PortableWorkstationsCataclysm() {
    }

    public static void open(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, ignored) -> new PortableWeaponfusionMenu(id, inventory),
                Component.translatable("cataclysm.container.weapon_fusion")));
    }

    private static final class PortableWeaponfusionMenu extends WeaponfusionMenu {
        private PortableWeaponfusionMenu(int id, Inventory inventory) {
            super(id, inventory, ContainerLevelAccess.create(inventory.player.level(), inventory.player.blockPosition()));
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
