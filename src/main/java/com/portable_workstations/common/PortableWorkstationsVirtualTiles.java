package com.portable_workstations.common;

import com.portable_workstations.network.PortableWorkstationsNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.TagValueInput;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public final class PortableWorkstationsVirtualTiles {
    private static final ThreadLocal<BlockEntity> VIRTUAL_TILE = new ThreadLocal<>();
    private static final Map<WorkstationType, ItemStack> CLIENT_STACKS = new EnumMap<>(WorkstationType.class);

    private PortableWorkstationsVirtualTiles() {
    }

    public static <T> T withVirtualTile(BlockEntity tile, Supplier<T> action) {
        VIRTUAL_TILE.set(tile);
        try {
            return action.get();
        } finally {
            VIRTUAL_TILE.remove();
        }
    }

    public static BlockEntity createVirtualTile(WorkstationType type, BlockPos pos, Level level, ItemStack source) {
        Block block = type.defaultBlock();
        if (!(block instanceof EntityBlock entityBlock)) {
            return null;
        }
        BlockEntity tile = entityBlock.newBlockEntity(pos, block.defaultBlockState());
        if (tile == null) {
            return null;
        }
        tile.setLevel(level);
        if (source != null && !source.isEmpty()) {
            TypedEntityData<BlockEntityType<?>> blockEntityData = source.get(DataComponents.BLOCK_ENTITY_DATA);
            if (blockEntityData != null) {
                tile.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), blockEntityData.copyTagWithoutId()));
            }
        }
        return tile;
    }

    public static BlockEntity consumeVirtualTile(BlockPos pos, Level level) {
        BlockEntity tile = VIRTUAL_TILE.get();
        if (tile != null) {
            VIRTUAL_TILE.remove();
            return tile;
        }
        if (!level.isClientSide()) {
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

    public static BlockPos virtualPosition(WorkstationType type) {
        return switch (type) {
            case APOTHEOSIS_SIMPLE_REFORGING_TABLE -> new BlockPos(-1, -65, 0);
            case APOTHEOSIS_REFORGING_TABLE -> new BlockPos(-2, -65, 0);
            case APOTHEOSIS_SALVAGING_TABLE -> new BlockPos(-3, -65, 0);
            case APOTHEOSIS_GEM_CUTTING_TABLE -> new BlockPos(-4, -65, 0);
            case APOTHEOSIS_AUGMENTING_TABLE -> new BlockPos(-5, -65, 0);
            case APOTHEOSIS_GEM_CASE -> new BlockPos(-6, -65, 0);
            case APOTHEOSIS_ENDER_GEM_CASE -> new BlockPos(-7, -65, 0);
            case APOTHIC_ENCHANTING_LIBRARY -> new BlockPos(-8, -65, 0);
            case APOTHIC_ENCHANTING_ENDER_LIBRARY -> new BlockPos(-9, -65, 0);
            default -> null;
        };
    }

    private static WorkstationType typeAtVirtualPosition(BlockPos pos) {
        if (pos == null || pos.getY() != -65 || pos.getZ() != 0) {
            return null;
        }
        return switch (pos.getX()) {
            case -1 -> WorkstationType.APOTHEOSIS_SIMPLE_REFORGING_TABLE;
            case -2 -> WorkstationType.APOTHEOSIS_REFORGING_TABLE;
            case -3 -> WorkstationType.APOTHEOSIS_SALVAGING_TABLE;
            case -4 -> WorkstationType.APOTHEOSIS_GEM_CUTTING_TABLE;
            case -5 -> WorkstationType.APOTHEOSIS_AUGMENTING_TABLE;
            case -6 -> WorkstationType.APOTHEOSIS_GEM_CASE;
            case -7 -> WorkstationType.APOTHEOSIS_ENDER_GEM_CASE;
            case -8 -> WorkstationType.APOTHIC_ENCHANTING_LIBRARY;
            case -9 -> WorkstationType.APOTHIC_ENCHANTING_ENDER_LIBRARY;
            default -> null;
        };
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
        if (!(menu instanceof PortableWorkstationsMenuAccess access)) {
            return;
        }
        WorkstationType type = typeAtVirtualPosition(access.portableWorkstations$getPos());
        if (type == null) {
            return;
        }
        BlockEntity tile = access.portableWorkstations$getTile();
        if (tile != null) {
            saveTileToPlayer(player, type, tile);
        }
    }

    public static void notifyTileChanged(BlockEntity tile) {
        if (tile == null || !(tile.getLevel() instanceof ServerLevel level)) {
            return;
        }
        WorkstationType type = typeAtVirtualPosition(tile.getBlockPos());
        if (type == null) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (!(player.containerMenu instanceof PortableWorkstationsMenuAccess access)) {
                continue;
            }
            if (access.portableWorkstations$getTile() != tile) {
                continue;
            }
            saveTileToPlayer(player, type, tile);
        }
    }

    private static void saveTileToPlayer(ServerPlayer player, WorkstationType type, BlockEntity tile) {
        PortableWorkstationsData data = player.getData(PortableWorkstationsCapability.DATA);
        PortableWorkstationsData.WorkstationEntry entry = data.entry(type);
        if (entry == null) {
            return;
        }
        CompoundTag state = tile.saveWithoutMetadata(player.level().registryAccess());
        if (state.isEmpty()) {
            entry.displayStack().remove(DataComponents.BLOCK_ENTITY_DATA);
        } else {
            entry.displayStack().set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(tile.getType(), state));
        }
        PortableWorkstationsNetwork.sync(player);
    }
}
