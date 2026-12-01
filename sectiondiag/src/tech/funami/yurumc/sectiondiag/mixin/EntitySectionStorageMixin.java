package tech.funami.yurumc.sectiondiag.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.world.level.entity.EntitySectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.funami.yurumc.sectiondiag.SectionDiag;

/**
 * The only two writes to {@code sections}: creating a section for an entity and dropping an empty one. Report the
 * ones that actually change the map.
 */
@Mixin(EntitySectionStorage.class)
public abstract class EntitySectionStorageMixin {

	@WrapOperation(method = "getOrCreateSection",
		at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/Long2ObjectMap;computeIfAbsent(JLit/unimi/dsi/fastutil/longs/Long2ObjectFunction;)Ljava/lang/Object;"))
	private Object yurumc$reportCreate(Long2ObjectMap<?> sections, long sectionPos, Long2ObjectFunction<?> factory, Operation<Object> original) {
		int before = sections.size();
		Object section = original.call(sections, sectionPos, factory);
		if (sections.size() != before) {
			SectionDiag.changed(this, "added", sectionPos);
		}
		return section;
	}

	@WrapOperation(method = "remove",
		at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/Long2ObjectMap;remove(J)Ljava/lang/Object;"))
	private Object yurumc$reportRemove(Long2ObjectMap<?> sections, long sectionPos, Operation<Object> original) {
		Object removed = original.call(sections, sectionPos);
		if (removed != null) {
			SectionDiag.changed(this, "removed", sectionPos);
		}
		return removed;
	}
}
