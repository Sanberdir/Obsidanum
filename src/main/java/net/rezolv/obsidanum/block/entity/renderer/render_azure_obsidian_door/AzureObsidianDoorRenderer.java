package net.rezolv.obsidanum.block.entity.renderer.render_azure_obsidian_door;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.rezolv.obsidanum.block.custom.multiblock_provider.MultiblockHandler;
import net.rezolv.obsidanum.block.entity.AzureObsidianDoorEntity;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class AzureObsidianDoorRenderer extends GeoBlockRenderer<AzureObsidianDoorEntity> {
    public AzureObsidianDoorRenderer(BlockEntityRendererProvider.Context context) {
        super(new AzureObsidianDoorModel());
    }
    @Override
    public boolean shouldRender(AzureObsidianDoorEntity animatable,
                                Vec3 cameraPos) {
        BlockState state = animatable.getBlockState();

        // проверка на центр
        boolean isCenter = true;
        IntegerProperty wProp = findIntProp(state, MultiblockHandler.WIDTH);
        IntegerProperty hProp = findIntProp(state, MultiblockHandler.HEIGHT);

        if (wProp != null && hProp != null) {
            int w = state.getValue(wProp);
            int h = state.getValue(hProp);
            isCenter = (w == 1 && h == 0);
        }

        return isCenter; // только центральный блок рендерится
    }

    private static IntegerProperty findIntProp(BlockState state, String name) {
        for (Property<?> p : state.getProperties()) {
            if (p instanceof IntegerProperty ip && p.getName().equals(name)) {
                return ip;
            }
        }
        return null;
    }
}
