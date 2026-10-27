package com.portable_workstations.client;

import com.portable_workstations.common.PortableWorkstationsApotheosis;
import com.portable_workstations.common.PortableWorkstationsMenuAccess;
import com.portable_workstations.common.WorkstationType;
import dev.shadowsoffire.apotheosis.ench.library.EnchLibraryContainer;
import dev.shadowsoffire.apotheosis.ench.library.EnchLibraryTile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.Minecraft;

public final class PortableWorkstationsApotheosisClient {
    private PortableWorkstationsApotheosisClient() {
    }

    // 将同步到客户端的原生图书馆状态应用到当前虚拟菜单。
    public static void applyLibraryState() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !(minecraft.player.containerMenu instanceof EnchLibraryContainer menu)) {
            return;
        }

        PortableWorkstationsMenuAccess menuAccess = (PortableWorkstationsMenuAccess) menu;
        WorkstationType type = PortableWorkstationsApotheosis.virtualType(menuAccess.portableWorkstations$getPos());
        if (type != WorkstationType.APOTHEOSIS_LIBRARY && type != WorkstationType.APOTHEOSIS_ENDER_LIBRARY) {
            return;
        }

        BlockEntity tile = menuAccess.portableWorkstations$getTile();
        ItemStack stack = PortableWorkstationsApotheosis.clientStack(type);
        CompoundTag state = BlockItem.getBlockEntityData(stack);
        if (tile instanceof EnchLibraryTile libraryTile && state != null) {
            libraryTile.load(state);
            menu.onChanged();
        }
    }
}
