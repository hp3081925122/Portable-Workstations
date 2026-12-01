package com.portable_workstations.client;

import com.portable_workstations.common.PortableWorkstationsConfig;
import com.portable_workstations.common.PortableWorkstationsVirtualTiles;
import com.portable_workstations.common.WorkstationType;
import com.portable_workstations.network.PortableWorkstationsNetwork;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.List;

public final class PortableWorkstationsClientState {
    private static List<ClientEntry> entries = List.of();
    private static int bookshelves;

    private PortableWorkstationsClientState() {
    }

    public static void apply(List<PortableWorkstationsNetwork.SyncEntry> syncedEntries, int syncedBookshelves) {
        PortableWorkstationsVirtualTiles.clearClientStacks();
        List<ClientEntry> next = new ArrayList<>();
        for (PortableWorkstationsNetwork.SyncEntry syncedEntry : syncedEntries) {
            WorkstationType type = WorkstationType.byId(syncedEntry.type());
            if (!syncedEntry.stack().isEmpty() && type != null && type.matches(syncedEntry.stack()) && !PortableWorkstationsConfig.isBlacklisted(syncedEntry.stack())) {
                next.add(new ClientEntry(type, syncedEntry.stack().copyWithCount(1)));
                if (type.isBlockEntityBacked()) {
                    PortableWorkstationsVirtualTiles.setClientStack(type, syncedEntry.stack());
                }
            }
        }
        entries = List.copyOf(next);
        bookshelves = Math.max(0, Math.min(15, syncedBookshelves));
        if (ModList.get().isLoaded("apotheosis")) {
            PortableWorkstationsApotheosisClient.applyState();
        }
        if (ModList.get().isLoaded("apothic_enchanting")) {
            PortableWorkstationsApothicEnchantingClient.applyState();
        }
    }

    public static List<ClientEntry> entries() {
        return entries;
    }

    public record ClientEntry(WorkstationType type, ItemStack stack) {
    }
}
