package tech.funami.yurumc.veilsodiumfix;

import com.bawnorton.mixinsquared.api.MixinCanceller;

import java.util.List;

/**
 * Sodium 0.8.14-beta.3 renamed every {@code ModelQuadView} method with a {@code sodium$} prefix
 * ({@code getTexV} is now {@code sodium$getTexV}). Veil's NeoForge fluid mixin still targets {@code getTexV}, finds
 * nothing in {@code DefaultFluidRenderer.writeQuad} and, being a required injection, crashes the client when the first
 * world loads. Cancel it here; {@code mixin.DefaultFluidRendererMixin} does the same work against the new names.
 * Found by MixinSquared through META-INF/services.
 */
public class VeilFluidMixinCanceller implements MixinCanceller {

	private static final String VEIL_FLUID_MIXIN = "foundry.veil.forge.mixin.compat.sodium.DefaultFluidRendererMixin";

	@Override
	public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
		return VEIL_FLUID_MIXIN.equals(mixinClassName);
	}
}
