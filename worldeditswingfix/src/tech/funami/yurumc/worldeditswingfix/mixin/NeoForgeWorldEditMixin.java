package tech.funami.yurumc.worldeditswingfix.mixin;

import com.sk89q.worldedit.neoforge.NeoForgeWorldEdit;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * WorldEdit handles arm swings from an injection at the head of {@code handleAnimate}, which runs before vanilla's
 * {@code ensureRunningOnSameThread}: the first call comes from the Netty IO thread, and WorldEdit's debouncer then
 * drops the second one, when vanilla re-runs the packet on the server thread. So swing actions ran off the server
 * thread; the navigation wand's jump teleports the player from there, which adds and removes entity sections while
 * the server thread iterates them (Lithium's spawn count crashed with "this.wrapped is null"). Skip the off-thread
 * call; the server-thread re-run then handles the swing, exactly once.
 */
@Mixin(value = NeoForgeWorldEdit.class, remap = false)
public abstract class NeoForgeWorldEditMixin {

	@Inject(method = "onLeftClickAir", at = @At("HEAD"), cancellable = true, remap = false)
	private void yurumc$onlyOnServerThread(ServerPlayer player, InteractionHand hand, CallbackInfo ci) {
		if (!player.server.isSameThread()) {
			ci.cancel();
		}
	}
}
