package com.portable_workstations.common;

import com.github.L_Ender.cataclysm.inventory.WeaponfusionMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;

public final class PortableWorkstationsCataclysm {
    private PortableWorkstationsCataclysm() {
    }

    public static void open(ServerPlayer player) {
        Level level = player.level();
        BlockPos pos = player.blockPosition();
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, ignored) -> new PortableWeaponfusionMenu(id, inventory, ContainerLevelAccess.create(level, pos)),
                Component.translatable("cataclysm.container.weapon_fusion")));
    }

    private static final class PortableWeaponfusionMenu extends WeaponfusionMenu {
        private PortableWeaponfusionMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
