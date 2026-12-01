package com.portable_workstations.common;

import com.portable_workstations.network.PortableWorkstationsNetwork;
import io.redspace.ironsspellbooks.block.scroll_forge.ScrollForgeTile;
import io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu;
import io.redspace.ironsspellbooks.gui.inscription_table.InscriptionTableMenu;
import io.redspace.ironsspellbooks.gui.scroll_forge.ScrollForgeMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.Optional;
import java.util.function.BiFunction;

public final class PortableWorkstationsIronsSpellbooks {
    private static final int SCROLL_FORGE_RESULT_SLOT = 3;

    private PortableWorkstationsIronsSpellbooks() {
    }

    public static void open(ServerPlayer player, WorkstationType type, PortableWorkstationsData.WorkstationEntry entry) {
        switch (type) {
            case IRONS_SPELLBOOKS_INSCRIPTION_TABLE -> player.openMenu(new SimpleMenuProvider(
                    (id, inventory, ignored) -> new PortableInscriptionTableMenu(id, inventory, dynamicAccess(player)),
                    Component.translatable("block.irons_spellbooks.inscription_table")));
            case IRONS_SPELLBOOKS_ARCANE_ANVIL -> {
                player.openMenu(new SimpleMenuProvider(
                        (id, inventory, ignored) -> new PortableArcaneAnvilMenu(id, inventory, dynamicAccess(player)),
                        Component.translatable("ui.irons_spellbooks.arcane_anvil_title")));
                player.awardStat(Stats.INTERACT_WITH_ANVIL);
            }
            case IRONS_SPELLBOOKS_SCROLL_FORGE -> {
                BlockPos virtualPos = PortableWorkstationsVirtualTiles.virtualPosition(type);
                if (virtualPos == null) {
                    return;
                }
                BlockEntity tile = PortableWorkstationsVirtualTiles.createVirtualTile(type, virtualPos, player.serverLevel(), entry.blockEntityData());
                if (tile instanceof ScrollForgeTile scrollForgeTile) {
                    scrollForgeTile.getItemHandler().setStackInSlot(SCROLL_FORGE_RESULT_SLOT, ItemStack.EMPTY);
                    player.openMenu(scrollForgeTile, virtualPos);
                }
            }
            default -> {
            }
        }
    }

    public static ScrollForgeTile createClientScrollForgeTile(BlockPos pos, Level level) {
        if (!isScrollForgeVirtualPos(pos) || level == null) {
            return null;
        }
        BlockEntity tile = PortableWorkstationsVirtualTiles.consumeVirtualTile(pos, level);
        if (tile instanceof ScrollForgeTile scrollForgeTile) {
            scrollForgeTile.getItemHandler().setStackInSlot(SCROLL_FORGE_RESULT_SLOT, ItemStack.EMPTY);
            return scrollForgeTile;
        }
        return null;
    }

    public static boolean isScrollForgeVirtualPos(BlockPos pos) {
        return PortableWorkstationsVirtualTiles.virtualType(pos) == WorkstationType.IRONS_SPELLBOOKS_SCROLL_FORGE;
    }

    public static void onContainerClosed(ServerPlayer player, AbstractContainerMenu menu) {
        if (!(menu instanceof ScrollForgeMenu scrollForgeMenu)) {
            return;
        }
        ScrollForgeTile tile = scrollForgeMenu.blockEntity;
        if (tile == null || !isScrollForgeVirtualPos(tile.getBlockPos())) {
            return;
        }

        // 关闭界面前清空预览结果槽，只保存玩家放入的材料槽
        ItemStackHandler handler = tile.getItemHandler();
        handler.setStackInSlot(SCROLL_FORGE_RESULT_SLOT, ItemStack.EMPTY);
        boolean hasInputItems = hasInputItems(handler);

        PortableWorkstationsData data = player.getData(PortableWorkstationsCapability.DATA);
        PortableWorkstationsData.WorkstationEntry entry = data.entry(WorkstationType.IRONS_SPELLBOOKS_SCROLL_FORGE);
        if (entry == null) {
            return;
        }
        if (hasInputItems) {
            entry.setBlockEntityData(tile.saveWithoutMetadata(player.serverLevel().registryAccess()));
        } else {
            entry.setBlockEntityData(new CompoundTag());
        }
        PortableWorkstationsNetwork.sync(player);
    }

    private static boolean hasInputItems(ItemStackHandler handler) {
        for (int slot = 0; slot < SCROLL_FORGE_RESULT_SLOT; slot++) {
            if (!handler.getStackInSlot(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static ContainerLevelAccess dynamicAccess(ServerPlayer player) {
        return new ContainerLevelAccess() {
            @Override
            public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> function) {
                return Optional.of(function.apply(player.level(), player.blockPosition()));
            }
        };
    }

    private static final class PortableInscriptionTableMenu extends InscriptionTableMenu {
        private PortableInscriptionTableMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class PortableArcaneAnvilMenu extends ArcaneAnvilMenu {
        private PortableArcaneAnvilMenu(int id, Inventory inventory, ContainerLevelAccess access) {
            super(id, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
