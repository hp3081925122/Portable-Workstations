package com.portable_workstations.common;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

// 提供虚拟方块菜单访问位置和方块实体的统一接口。
public interface PortableWorkstationsMenuAccess {
    BlockPos portableWorkstations$getPos();

    BlockEntity portableWorkstations$getTile();
}
