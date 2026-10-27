package com.portable_workstations.mixin;

import com.portable_workstations.common.PortableWorkstationsApotheosis;
import com.portable_workstations.common.PortableWorkstationsMenuAccess;
import dev.shadowsoffire.placebo.menu.BlockEntityMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockEntityMenu.class, remap = false)
public abstract class BlockEntityMenuMixin implements PortableWorkstationsMenuAccess {
    @Shadow @Final @Mutable protected BlockEntity tile;
    @Shadow @Final protected BlockPos pos;

    // 向普通兼容逻辑暴露目标菜单的虚拟位置和方块实体。
    @Override
    public BlockPos portableWorkstations$getPos() {
        return this.pos;
    }

    @Override
    public BlockEntity portableWorkstations$getTile() {
        return this.tile;
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void portableWorkstations$setVirtualTile(MenuType<?> menuType, int id, Inventory inventory, BlockPos pos, CallbackInfo callbackInfo) {
        BlockEntity virtualTile = PortableWorkstationsApotheosis.consumeVirtualTile(menuType, pos, inventory.player.level());
        if (virtualTile != null) {
            this.tile = virtualTile;
        }
    }

    @Inject(method = {"stillValid", "m_6875_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void portableWorkstations$allowVirtualPosition(Player player, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (PortableWorkstationsApotheosis.isVirtualPosition(this.pos)) {
            callbackInfo.setReturnValue(true);
        }
    }
}
