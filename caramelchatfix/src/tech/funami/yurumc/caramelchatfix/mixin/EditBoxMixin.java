package tech.funami.yurumc.caramelchatfix.mixin;

import moe.caramel.chat.controller.EditBoxController;
import moe.caramel.chat.wrapper.AbstractIMEWrapper;
import moe.caramel.chat.wrapper.WrapperEditBox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * While the IME is composing, caramelChat shows the composition (preedit) inside the box: {@code value} is
 * {@code origin} with the preedit spliced in between {@code firstEndPos} and {@code secondStartPos}. Its
 * {@code onValueChange} hook then puts {@code value} back to {@code origin} without touching the cursor. A cursor
 * move during composition (arrow keys, Home/End, a click) clamps the cursor against the longer preview text first,
 * so the responder gets a cursor past the end of the text: the chat box's command suggestions then crash on
 * {@code substring(0, cursor)}, and a cursor past the preedit points a preedit-length too far right.
 *
 * <p>This leaves the preview before the move instead: {@code value} goes back to {@code origin} (as caramelChat's
 * own hook would do a moment later) and the target position and selection anchor are translated from preview
 * positions to positions in {@code origin}. Anything inside or right after the preedit maps to where the preedit
 * is inserted, so a commit that arrives after the key still lands where it was composed.
 */
@Mixin(EditBox.class)
public abstract class EditBoxMixin {
	@Shadow
	private String value;
	@Shadow
	private int highlightPos;

	@ModifyVariable(method = "moveCursorTo(IZ)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private int yurumc$leavePreview(int pos) {
		WrapperEditBox wrapper = EditBoxController.getWrapper((EditBox) (Object) this);
		if (wrapper == null || wrapper.getStatus() != AbstractIMEWrapper.InputStatus.PREVIEW) {
			return pos;
		}
		String origin = wrapper.getOrigin();
		int first = wrapper.getFirstEndPos();
		int second = wrapper.getSecondStartPos();
		int preedit = second - first;
		// Only while the box still shows the preview; after one move it already shows origin
		if (origin == null || preedit <= 0 || first < 0 || first > origin.length()
				|| this.value.length() != origin.length() + preedit) {
			return pos;
		}
		this.value = origin;
		this.highlightPos = Mth.clamp(yurumc$toOrigin(this.highlightPos, first, second), 0, origin.length());
		return yurumc$toOrigin(pos, first, second);
	}

	@Unique
	private static int yurumc$toOrigin(int pos, int first, int second) {
		if (pos <= first) {
			return pos;
		}
		if (pos < second) {
			return first;
		}
		return pos - (second - first);
	}
}
