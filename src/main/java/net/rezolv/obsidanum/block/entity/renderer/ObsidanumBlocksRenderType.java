package net.rezolv.obsidanum.block.entity.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.rezolv.obsidanum.block.entity.renderer.BlackDeathBlockRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class ObsidanumBlocksRenderType extends RenderType {
    public ObsidanumBlocksRenderType(String pName, VertexFormat pFormat, VertexFormat.Mode pMode, int pBufferSize, boolean pAffectsCrumbling, boolean pSortOnUpload, Runnable pSetupState, Runnable pClearState) {
        super(pName, pFormat, pMode, pBufferSize, pAffectsCrumbling, pSortOnUpload, pSetupState, pClearState);
    }
    private static final RenderType DEATH_BLOCK;
    private static final RenderType DEATH_BLOCK_GATEWAY;
    public static RenderType deathBlock() {
        return DEATH_BLOCK;
    }
    public static RenderType deathBlockGateway() {
        return DEATH_BLOCK_GATEWAY;
    }
    static  {
        DEATH_BLOCK = create("death_block", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 256, false, false, RenderType.CompositeState.builder().setShaderState(RENDERTYPE_END_PORTAL_SHADER).setTextureState(MultiTextureStateShard.builder().add(BlackDeathBlockRenderer.DEATH_BLOCK_GATEWAY_TEXTURE, false, false).add(net.rezolv.obsidanum.block.entity.renderer.BlackDeathBlockRenderer.DEATH_BLOCK_TEXTURE, false, false).build()).createCompositeState(false));
        DEATH_BLOCK_GATEWAY = create("death_block_gateway", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 256, false, false, RenderType.CompositeState.builder().setShaderState(RENDERTYPE_END_GATEWAY_SHADER).setTextureState(MultiTextureStateShard.builder().add(net.rezolv.obsidanum.block.entity.renderer.BlackDeathBlockRenderer.DEATH_BLOCK_GATEWAY_TEXTURE, false, false).add(BlackDeathBlockRenderer.DEATH_BLOCK_TEXTURE, false, false).build()).createCompositeState(false));
    }
}
