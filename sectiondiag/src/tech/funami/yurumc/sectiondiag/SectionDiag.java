package tech.funami.yurumc.sectiondiag;

import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Lithium's spawning count walks a level's entity section map lazily, so a section added or removed during that walk
 * (or from another thread at any time) breaks fastutil's iterator with "this.wrapped is null". This only records who
 * does it: each distinct stack is logged once, at most {@link #MAX_REPORTS} times in total.
 */
@Mod("yurumc_sectiondiag")
public final class SectionDiag {
	public static final Logger LOGGER = LoggerFactory.getLogger("yurumc_sectiondiag");
	private static final int MAX_REPORTS = 50;
	private static final Set<Integer> SEEN = ConcurrentHashMap.newKeySet();
	private static final AtomicInteger REPORTS = new AtomicInteger();

	/** The thread currently inside {@code NaturalSpawner.createState}, or null. */
	public static volatile Thread countingThread;

	public static void changed(Object storage, String what, long sectionPos) {
		Thread thread = Thread.currentThread();
		boolean duringCount = countingThread == thread;
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		boolean offThread = server != null && !server.isSameThread();
		if (!duringCount && !offThread) {
			return;
		}
		Throwable trace = new Throwable("entity section map changed here");
		if (!SEEN.add(Arrays.hashCode(trace.getStackTrace())) || REPORTS.incrementAndGet() > MAX_REPORTS) {
			return;
		}
		LOGGER.warn("Entity section map {}@{} {} section {} {} on thread {}", storage.getClass().getSimpleName(),
			Integer.toHexString(System.identityHashCode(storage)), what, sectionPos,
			duringCount ? "while the spawner was counting mobs" : "off the server thread", thread.getName(), trace);
	}

	public SectionDiag() {
	}
}
