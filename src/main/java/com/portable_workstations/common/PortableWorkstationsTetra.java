package com.portable_workstations.common;

import com.portable_workstations.network.PortableWorkstationsNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkHooks;
import se.mickelus.tetra.blocks.workbench.WorkbenchContainer;
import se.mickelus.tetra.blocks.workbench.WorkbenchTile;

import java.util.EnumMap;
import java.util.Map;

public final class PortableWorkstationsTetra {
    private static final Map<WorkstationType, ItemStack> CLIENT_STACKS = new EnumMap<>(WorkstationType.class);

    private PortableWorkstationsTetra() {
    }

    public static void open(ServerPlayer player, WorkstationType type, PortableWorkstationsData.WorkstationEntry entry) {
        BlockPos virtualPos = virtualPosition(type);
        if (virtualPos == null) {
            return;
        }
        WorkbenchTile tile = createVirtualTile(type, virtualPos, player.serverLevel(), entry.displayStack());
        if (tile != null) {
            NetworkHooks.openScreen(player, tile, virtualPos);
        }
    }

    public static WorkbenchTile createClientTile(BlockPos pos, Level level) {
        WorkstationType type = typeAtVirtualPosition(pos);
        if (type == null || level == null) {
            return null;
        }
        return createVirtualTile(type, pos, level, CLIENT_STACKS.get(type));
    }

    public static boolean isVirtualPosition(BlockPos pos) {
        return typeAtVirtualPosition(pos) != null;
    }

    public static WorkstationType virtualType(BlockPos pos) {
        return typeAtVirtualPosition(pos);
    }

    public static void clearClientStacks() {
        CLIENT_STACKS.clear();
    }

    public static void setClientStack(WorkstationType type, ItemStack stack) {
        if (type.isTetra()) {
            CLIENT_STACKS.put(type, stack.copyWithCount(1));
        }
    }

    public static ItemStack clientStack(WorkstationType type) {
        return CLIENT_STACKS.getOrDefault(type, ItemStack.EMPTY);
    }

    public static void onContainerClosed(ServerPlayer player, AbstractContainerMenu menu) {
        if (!(menu instanceof WorkbenchContainer container)) {
            return;
        }
        WorkbenchTile tile = container.getTileEntity();
        if (tile == null) {
            return;
        }
        WorkstationType type = typeAtVirtualPosition(tile.getBlockPos());
        if (type == null) {
            return;
        }
        saveTileToPlayer(player, type, tile);
    }

    public static void tileChanged(WorkbenchTile tile) {
        if (tile == null || !(tile.getLevel() instanceof ServerLevel level)) {
            return;
        }
        WorkstationType type = typeAtVirtualPosition(tile.getBlockPos());
        if (type == null) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (!(player.containerMenu instanceof WorkbenchContainer container)) {
                continue;
            }
            if (container.getTileEntity() != tile) {
                continue;
            }
            saveTileToPlayer(player, type, tile);
        }
    }

    private static void saveTileToPlayer(ServerPlayer player, WorkstationType type, BlockEntity tile) {
        player.getCapability(PortableWorkstationsCapability.DATA).ifPresent(data -> {
            PortableWorkstationsData.WorkstationEntry entry = data.entry(type);
            if (entry == null) {
                return;
            }
            CompoundTag state = tile.saveWithoutMetadata();
            if (state.isEmpty()) {
                entry.displayStack().removeTagKey("BlockEntityTag");
            } else {
                entry.displayStack().getOrCreateTag().put("BlockEntityTag", state);
            }
            PortableWorkstationsNetwork.sync(player);
        });
    }

    private static WorkbenchTile createVirtualTile(WorkstationType type, BlockPos pos, Level level, ItemStack source) {
        Block block = type.defaultBlock();
        if (block == net.minecraft.world.level.block.Blocks.AIR) {
            return null;
        }
        WorkbenchTile tile = new WorkbenchTile(pos, block.defaultBlockState());
        tile.setLevel(level);
        if (source != null && !source.isEmpty()) {
            CompoundTag state = BlockItem.getBlockEntityData(source);
            if (state != null) {
                tile.load(state);
            }
        }
        return tile;
    }

    private static BlockPos virtualPosition(WorkstationType type) {
        return switch (type) {
            case TETRA_BASIC_WORKBENCH -> new BlockPos(-30, -65, 0);
            case TETRA_FORGED_WORKBENCH -> new BlockPos(-31, -65, 0);
            default -> null;
        };
    }

    private static WorkstationType typeAtVirtualPosition(BlockPos pos) {
        if (pos == null || pos.getY() != -65 || pos.getZ() != 0) {
            return null;
        }
        return switch (pos.getX()) {
            case -30 -> WorkstationType.TETRA_BASIC_WORKBENCH;
            case -31 -> WorkstationType.TETRA_FORGED_WORKBENCH;
            default -> null;
        };
    }
}
