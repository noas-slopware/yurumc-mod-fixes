package tech.funami.yurumc.sectiondiag.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.NaturalSpawner;
import org.spongepowered.asm.mixin.Mixin;
import tech.funami.yurumc.sectiondiag.SectionDiag;

/** Marks the mob count, which is where Lithium walks the section map. */
@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {

	@WrapMethod(method = "createState")
	private static NaturalSpawner.SpawnState yurumc$markCount(int spawnableChunkCount, Iterable<Entity> entities, NaturalSpawner.ChunkGetter chunkGetter,
		LocalMobCapCalculator calculator, Operation<NaturalSpawner.SpawnState> original) {
		Thread previous = SectionDiag.countingThread;
		SectionDiag.countingThread = Thread.currentThread();
		try {
			return original.call(spawnableChunkCount, entities, chunkGetter, calculator);
		} finally {
			SectionDiag.countingThread = previous;
		}
	}
}
