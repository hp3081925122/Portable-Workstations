package com.portable_workstations.common;

import com.portable_workstations.Portable_workstations;
import com.portable_workstations.network.PortableWorkstationsNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Portable_workstations.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class PortableWorkstationsEvents {
    private PortableWorkstationsEvents() {
    }

    @SubscribeEvent
    public static void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PortableWorkstationsNetwork.sync(player);
        }
    }

    @SubscribeEvent
    public static void playerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PortableWorkstationsNetwork.sync(player);
        }
    }

    @SubscribeEvent
    public static void playerRespawned(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PortableWorkstationsNetwork.sync(player);
        }
    }

    @SubscribeEvent
    public static void playerContainerClosed(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PortableWorkstationsVirtualTiles.onContainerClosed(player, event.getContainer());
            if (ModList.get().isLoaded("irons_spellbooks")) {
                PortableWorkstationsIronsSpellbooks.onContainerClosed(player, event.getContainer());
            }
        }
    }

    @SubscribeEvent
    public static void playerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        PortableWorkstationsData data = player.getData(PortableWorkstationsCapability.DATA);
        data.tickFurnaces(player.serverLevel());
        data.tickBrewingStands(player.serverLevel(), player.blockPosition());
        if (ModList.get().isLoaded("aether")) {
            PortableWorkstationsAether.tick(player, data);
        }
        if (player.containerMenu != player.inventoryMenu) {
            player.containerMenu.broadcastChanges();
        }
    }
}
