package net.rezolv.obsidanum.block.entity.renderer.render_azure_obsidian_door;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.rezolv.obsidanum.Obsidanum;
import net.rezolv.obsidanum.block.custom.multiblock_provider.MultiblockHandler;
import net.rezolv.obsidanum.block.entity.AzureObsidianDoorEntity;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.model.GeoModel;

import java.util.Map;

public class AzureObsidianDoorModel extends GeoModel<AzureObsidianDoorEntity> {

    @Override
    public ResourceLocation getModelResource(AzureObsidianDoorEntity animatable) {
        return new ResourceLocation(Obsidanum.MOD_ID, "geo/azure_obsidian_door.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(AzureObsidianDoorEntity animatable) {
        BlockState state = animatable.getBlockState();
        boolean active = false;

        if (state != null) {
            for (Property<?> p : state.getProperties()) {
                if (p instanceof BooleanProperty bp && "active".equals(bp.getName())) {
                    active = state.getValue(bp);
                    break;
                }
            }
        }

        String texturePath = "textures/block/azure_obsidian_door" + (active ? "_active" : "") + ".png";
        return new ResourceLocation(Obsidanum.MOD_ID, texturePath);
    }

    @Override
    public ResourceLocation getAnimationResource(AzureObsidianDoorEntity animatable) {
        return new ResourceLocation(Obsidanum.MOD_ID, "animations/azure_obsidian_door.animation.json");
    }

    @Override
    public void setCustomAnimations(AzureObsidianDoorEntity animatable, long instanceId, AnimationState<AzureObsidianDoorEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        BlockState state = animatable.getBlockState();
        boolean isOpen = false;

        if (state != null) {
            for (Property<?> p : state.getProperties()) {
                if (p instanceof BooleanProperty bp && "open".equals(bp.getName())) {
                    isOpen = state.getValue(bp);
                    break;
                }
            }
        }

        // Просто запускаем анимацию напрямую
        if (isOpen) {
            animationState.getController().setAnimation(RawAnimation.begin().thenPlay("open"));
        } else {
            animationState.getController().setAnimation(RawAnimation.begin().thenPlay("close"));
        }
    }
}
