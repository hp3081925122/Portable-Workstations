package com.portable_workstations.common;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface PortableWorkstationsMenuAccess {
    BlockPos portableWorkstations$getPos();

    BlockEntity portableWorkstations$getTile();
}
