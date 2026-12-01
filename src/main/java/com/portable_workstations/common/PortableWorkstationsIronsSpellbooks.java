package com.portable_workstations.common;

import com.portable_workstations.network.PortableWorkstationsNetwork;
import io.redspace.ironsspellbooks.block.scroll_forge.ScrollForgeTile;
import io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu;
import io.redspace.ironsspellbooks.gui.inscription_table.InscriptionTableMenu;
import io.redspace.ironsspellbooks.gui.scroll_forge.ScrollForgeMenu;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;

public final class PortableWorkstationsIronsSpellbooks {
    private static final BlockPos SCROLL_FORGE_VIRTUAL_POS = new BlockPos(-40, -65, 0);
    private static final int SCROLL_FORGE_RESULT_SLOT = 3;
    private static final Map<WorkstationType, ItemStack> CLIENT_STACKS = new EnumMap<>(WorkstationType.class);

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
                ScrollForgeTile tile = createVirtualTile(SCROLL_FORGE_VIRTUAL_POS, player.serverLevel(), entry.displayStack());
                if (tile != null) {
                    NetworkHooks.openScreen(player, tile, SCROLL_FORGE_VIRTUAL_POS);
                }
            }
            default -> {
            }
        }
    }

    public static ScrollForgeTile createClientTile(BlockPos pos, Level level) {
        if (!isVirtualPosition(pos) || level == null) {
            return null;
        }
        return createVirtualTile(pos, level, CLIENT_STACKS.get(WorkstationType.IRONS_SPELLBOOKS_SCROLL_FORGE));
    }

    public static boolean isVirtualPosition(BlockPos pos) {
        return SCROLL_FORGE_VIRTUAL_POS.equals(pos);
    }

    public static void clearClientStacks() {
        CLIENT_STACKS.clear();
    }

    public static void setClientStack(WorkstationType type, ItemStack stack) {
        if (type.isIronsSpellbooks()) {
            CLIENT_STACKS.put(type, stack.copyWithCount(1));
        }
    }

    public static void onContainerClosed(ServerPlayer player, AbstractContainerMenu menu) {
        if (!(menu instanceof ScrollForgeMenu scrollForgeMenu)) {
            return;
        }
        ScrollForgeTile tile = scrollForgeMenu.blockEntity;
        if (tile == null || !isVirtualPosition(tile.getBlockPos())) {
            return;
        }

        // 关闭界面前清空预览结果槽，只保存玩家放入的材料槽
        ItemStackHandler handler = tile.getItemHandler();
        handler.setStackInSlot(SCROLL_FORGE_RESULT_SLOT, ItemStack.EMPTY);
        boolean hasInputItems = hasInputItems(handler);

        player.getCapability(PortableWorkstationsCapability.DATA).ifPresent(data -> {
            PortableWorkstationsData.WorkstationEntry entry = data.entry(WorkstationType.IRONS_SPELLBOOKS_SCROLL_FORGE);
            if (entry == null) {
                return;
            }
            if (hasInputItems) {
                BlockItem.setBlockEntityData(entry.displayStack(), tile.getType(), tile.saveWithoutMetadata());
            } else {
                entry.displayStack().removeTagKey("BlockEntityTag");
            }
            PortableWorkstationsNetwork.sync(player);
        });
    }

    private static boolean hasInputItems(ItemStackHandler handler) {
        for (int slot = 0; slot < SCROLL_FORGE_RESULT_SLOT; slot++) {
            if (!handler.getStackInSlot(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static ScrollForgeTile createVirtualTile(BlockPos pos, Level level, ItemStack source) {
        ScrollForgeTile tile = new ScrollForgeTile(pos, BlockRegistry.SCROLL_FORGE_BLOCK.get().defaultBlockState());
        tile.setLevel(level);
        if (source != null && !source.isEmpty()) {
            CompoundTag state = BlockItem.getBlockEntityData(source);
            if (state != null) {
                tile.load(state);
            }
        }
        tile.getItemHandler().setStackInSlot(SCROLL_FORGE_RESULT_SLOT, ItemStack.EMPTY);
        return tile;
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
