package com.portable_workstations.client;

import com.portable_workstations.common.PortableWorkstationsApotheosis;
import com.portable_workstations.common.PortableWorkstationsConfig;
import com.portable_workstations.common.PortableWorkstationsIronsSpellbooks;
import com.portable_workstations.common.PortableWorkstationsTetra;
import com.portable_workstations.common.PortableWorkstationsTinkers;
import com.portable_workstations.common.WorkstationType;
import com.portable_workstations.network.PortableWorkstationsNetwork;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

import java.util.ArrayList;
import java.util.List;

public final class PortableWorkstationsClientState {
    private static List<ClientEntry> entries = List.of();
    private static int bookshelves;

    private PortableWorkstationsClientState() {
    }

    public static void apply(List<PortableWorkstationsNetwork.SyncEntry> syncedEntries, int syncedBookshelves) {
        boolean apotheosisLoaded = ModList.get().isLoaded("apotheosis");
        boolean tinkersLoaded = ModList.get().isLoaded("tconstruct");
        boolean tetraLoaded = ModList.get().isLoaded("tetra");
        boolean ironsSpellbooksLoaded = ModList.get().isLoaded("irons_spellbooks");
        if (apotheosisLoaded) {
            PortableWorkstationsApotheosis.clearClientStacks();
        }
        if (tinkersLoaded) {
            PortableWorkstationsTinkers.clearClientStacks();
        }
        if (tetraLoaded) {
            PortableWorkstationsTetra.clearClientStacks();
        }
        if (ironsSpellbooksLoaded) {
            PortableWorkstationsIronsSpellbooks.clearClientStacks();
        }
        List<ClientEntry> next = new ArrayList<>();
        for (PortableWorkstationsNetwork.SyncEntry syncedEntry : syncedEntries) {
            WorkstationType type = WorkstationType.byId(syncedEntry.type());
            if (!syncedEntry.stack().isEmpty() && type != null && type.matches(syncedEntry.stack()) && !PortableWorkstationsConfig.isBlacklisted(syncedEntry.stack())) {
                next.add(new ClientEntry(type, syncedEntry.stack().copyWithCount(1)));
                if (apotheosisLoaded && type.isApotheosis()) {
                    PortableWorkstationsApotheosis.setClientStack(type, syncedEntry.stack());
                } else if (tinkersLoaded && type.isTinkersConstruct()) {
                    PortableWorkstationsTinkers.setClientStack(type, syncedEntry.stack());
                } else if (tetraLoaded && type.isTetra()) {
                    PortableWorkstationsTetra.setClientStack(type, syncedEntry.stack());
                } else if (ironsSpellbooksLoaded && type.isIronsSpellbooks()) {
                    PortableWorkstationsIronsSpellbooks.setClientStack(type, syncedEntry.stack());
                }
            }
        }
        entries = List.copyOf(next);
        bookshelves = Math.max(0, Math.min(15, syncedBookshelves));
        if (apotheosisLoaded) {
            PortableWorkstationsApotheosisClient.applyLibraryState();
        }
        if (tetraLoaded) {
            PortableWorkstationsTetraClient.applyWorkbenchState();
        }
    }

    public static List<ClientEntry> entries() {
        return entries;
    }

    public record ClientEntry(WorkstationType type, ItemStack stack) {
    }
}
