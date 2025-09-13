package net.rezolv.obsidanum.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlackDeathBlockEntity extends BlockEntity {
    public BlackDeathBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLACK_DEATH_BLOCK.get(), pos, state);
    }
}
