package net.rezolv.obsidanum.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.rezolv.obsidanum.block.custom.azure_obsidian_door.AzureObsidianDoor;
import net.rezolv.obsidanum.block.custom.multiblock_provider.MultiblockHandler;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.RenderUtils;

public class AzureObsidianDoorEntity extends BlockEntity implements GeoBlockEntity {
    private AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);


    public AzureObsidianDoorEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AZURE_OBSIDIAN_DOOR.get(), pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this, "door_controller", 0, this::predicate));
    }

    private <T extends GeoAnimatable> PlayState predicate(AnimationState<T> animationState) {
        BlockState state = getBlockState();
        boolean isOpen = false;

        // Проверяем состояние блока
        if (state != null) {
            for (Property<?> property : state.getProperties()) {
                if (property instanceof BooleanProperty booleanProperty && "open".equals(booleanProperty.getName())) {
                    isOpen = state.getValue(booleanProperty);
                    break;
                }
            }
        }

        AnimationController<T> controller = animationState.getController();

        if (isOpen) {
            // Если дверь открыта, воспроизводим анимацию открытия
            controller.setAnimation(RawAnimation.begin().thenPlay("open"));
        } else {
            // Если дверь закрыта, воспроизводим анимацию закрытия
            controller.setAnimation(RawAnimation.begin().thenPlay("close"));
        }

        return PlayState.CONTINUE;
    }



    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object blockEntity) {
        return RenderUtils.getCurrentTick();
    }
}