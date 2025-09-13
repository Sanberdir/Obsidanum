package net.rezolv.obsidanum.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.rezolv.obsidanum.block.entity.BlackDeathBlockEntity;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class BlackDeathBlockRenderer implements BlockEntityRenderer<BlackDeathBlockEntity> {
    public static final ResourceLocation DEATH_BLOCK_TEXTURE = new ResourceLocation("textures/entity/death_block_up.png");
    public static final ResourceLocation DEATH_BLOCK_GATEWAY_TEXTURE = new ResourceLocation("textures/entity/death_block.png");


    public BlackDeathBlockRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(BlackDeathBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer vertexConsumer = buffer.getBuffer(ObsidanumBlocksRenderType.deathBlock());

        // Рендерим внешние грани (передаём только matrix и consumer)
        renderOuterCube(matrix, vertexConsumer);

        // Рендерим внутренние грани (чтобы блок выглядел заполненным)
        renderInnerCube(matrix, vertexConsumer, 0.001F, 0.999F); // Слегка сдвигаем, чтобы избежать z-fighting
    }

    // Рендер внешнего куба (без параметров offset)
    private void renderOuterCube(Matrix4f matrix, VertexConsumer consumer) {
        float offsetDown = 0.375F;
        float offsetUp = 0.75F;

        renderFace(matrix, consumer, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, Direction.SOUTH);
        renderFace(matrix, consumer, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, Direction.NORTH);
        renderFace(matrix, consumer, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, Direction.EAST);
        renderFace(matrix, consumer, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, Direction.WEST);
        renderFace(matrix, consumer, 0.0F, 1.0F, offsetDown, offsetDown, 0.0F, 0.0F, 1.0F, 1.0F, Direction.DOWN);
        renderFace(matrix, consumer, 0.0F, 1.0F, offsetUp, offsetUp, 1.0F, 1.0F, 0.0F, 0.0F, Direction.UP);
    }

    // Рендер внутреннего куба (чтобы не было пустоты)
    private void renderInnerCube(Matrix4f matrix, VertexConsumer consumer, float min, float max) {
        // Внутренние грани (развёрнуты в обратную сторону)
        renderFace(matrix, consumer, min, max, min, max, max, max, max, max, Direction.SOUTH);
        renderFace(matrix, consumer, min, max, max, min, min, min, min, min, Direction.NORTH);
        renderFace(matrix, consumer, max, max, max, min, min, max, max, min, Direction.EAST);
        renderFace(matrix, consumer, min, min, min, max, min, max, max, min, Direction.WEST);
        renderFace(matrix, consumer, min, max, min, min, min, min, max, max, Direction.DOWN);
        renderFace(matrix, consumer, min, max, max, max, max, max, min, min, Direction.UP);
    }

    private void renderFace(Matrix4f matrix, VertexConsumer consumer, float x0, float x1, float y0, float y1, float z0, float z1, float z2, float z3, Direction dir) {
        consumer.vertex(matrix, x0, y0, z0).endVertex();
        consumer.vertex(matrix, x1, y0, z1).endVertex();
        consumer.vertex(matrix, x1, y1, z2).endVertex();
        consumer.vertex(matrix, x0, y1, z3).endVertex();
    }
}