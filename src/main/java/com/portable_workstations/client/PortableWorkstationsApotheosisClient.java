package com.portable_workstations.client;

import com.portable_workstations.common.PortableWorkstationsMenuAccess;
import com.portable_workstations.common.PortableWorkstationsVirtualTiles;
import com.portable_workstations.common.WorkstationType;
import dev.shadowsoffire.apotheosis.socket.gem.storage.GemCaseMenu;
import dev.shadowsoffire.apotheosis.socket.gem.storage.GemCaseTile;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class PortableWorkstationsApotheosisClient {
    private PortableWorkstationsApotheosisClient() {
    }

    public static void applyState() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || !(minecraft.player.containerMenu instanceof GemCaseMenu menu)) {
            return;
        }
        if (!(menu instanceof PortableWorkstationsMenuAccess menuAccess)) {
            return;
        }
        WorkstationType type = PortableWorkstationsVirtualTiles.virtualType(menuAccess.portableWorkstations$getPos());
        if (type != WorkstationType.APOTHEOSIS_GEM_CASE && type != WorkstationType.APOTHEOSIS_ENDER_GEM_CASE) {
            return;
        }
        BlockEntity tile = menuAccess.portableWorkstations$getTile();
        ItemStack stack = PortableWorkstationsVirtualTiles.clientStack(type);
        CustomData customData = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (tile instanceof GemCaseTile gemCaseTile && customData != null && !customData.isEmpty()) {
            gemCaseTile.loadWithComponents(customData.copyTag(), minecraft.level.registryAccess());
            menu.onChanged();
        }
    }
}
