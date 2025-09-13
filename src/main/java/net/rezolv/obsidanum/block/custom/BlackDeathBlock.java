package net.rezolv.obsidanum.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.rezolv.obsidanum.block.entity.BlackDeathBlockEntity;
import net.rezolv.obsidanum.sound.SoundsObs;

public class BlackDeathBlock extends Block implements EntityBlock {
    public BlackDeathBlock(Properties properties) {
        super(properties);
    }
    private static final SoundEvent BREAK_SOUND = SoundsObs.DESTROY_DEATH_BLOCK.get();
    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.INVISIBLE;
    }
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            // Воспроизводим звук при удалении/замене блока
            level.playSound(null, pos, BREAK_SOUND, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof ItemEntity) return;
        if (entity instanceof Player player && player.isCreative()) return;
        entity.kill();
    }



    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlackDeathBlockEntity(pos, state);
    }
}
