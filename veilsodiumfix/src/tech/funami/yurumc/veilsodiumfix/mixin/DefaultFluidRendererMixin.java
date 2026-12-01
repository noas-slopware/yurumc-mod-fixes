package tech.funami.yurumc.veilsodiumfix.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import foundry.veil.ext.sodium.ChunkVertexEncoderVertexExtension;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.buffers.ChunkModelBuilder;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.DefaultFluidRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Veil's own fluid mixin (cancelled by {@code VeilFluidMixinCanceller}), retargeted to Sodium 0.8.14-beta.3's
 * {@code sodium$}-prefixed {@code ModelQuadView} methods: give every fluid vertex the quad's face normal, which Veil's
 * extended chunk vertex format carries for its deferred renderer.
 */
@Mixin(value = DefaultFluidRenderer.class, remap = false)
public abstract class DefaultFluidRendererMixin {

	@Shadow
	@Final
	private ChunkVertexEncoder.Vertex[] vertices;

	@Inject(method = "writeQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;sodium$getTexV(I)F"), remap = false)
	private void yurumc$bufferNormal(ChunkModelBuilder builder, TranslucentGeometryCollector collector, Material material, BlockPos offset, ModelQuadView quad, ModelQuadFacing facing, boolean flip, CallbackInfo ci, @Local(ordinal = 0) int i) {
		ChunkVertexEncoder.Vertex out = this.vertices[flip ? 3 - i + 1 & 3 : i];
		((ChunkVertexEncoderVertexExtension) out).veil$setNormal(quad.sodium$getFaceNormal());
	}
}
