package net.sombrius.thedeepvoid.port;

import net.sombrius.thedeepvoid.port.bus.ServerTickEvent;
import net.sombrius.thedeepvoid.port.bus.ModBus;
import net.sombrius.thedeepvoid.port.bus.EventPriority;
import net.sombrius.thedeepvoid.network.TheDeepVoidModVariables;
import net.sombrius.thedeepvoid.init.TheDeepVoidModGameRules;
import net.sombrius.thedeepvoid.configuration.DeepVoidConfigConfiguration;
import net.sombrius.thedeepvoid.TheDeepVoidMod;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.List;
import java.util.Collections;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.ArrayList;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Field;

/**
 * Dedicated server self-test, inert unless the {@code deepvoid.servertest} system property is set
 * ({@code tools/servertest.sh}, {@code -Pservertest=fresh|restart}). On the first server tick it checks the structures
 * {@code CultTemplePlacementProcedure} places once per world when the levels load (the cult temple in the overworld, the
 * Weaver's sepulcher in the Deep Void, the pit in the Pit): every non-air block of the template has to be in the world,
 * and the map variables have to remember them. {@code fresh} (a new world) then swaps one block of each structure for
 * glass; {@code restart} (the same world started again) expects the glass, so the structures were not placed a second
 * time. Logs {@code [servertest] PASS} or {@code [servertest] FAIL} and stops the server (the world is saved).
 */
public final class PortServerTest {
	public static final String MODE = System.getProperty("deepvoid.servertest");
	private static final BlockState MARK = Blocks.GLASS.defaultBlockState();
	private static boolean done;

	private PortServerTest() {
	}

	/** Called from {@link TheDeepVoidMod#init()}: no listener at all unless the property is set */
	public static void register() {
		if (MODE != null)
			ModBus.add(ServerTickEvent.Post.class, EventPriority.NORMAL, PortServerTest::tick);
	}

	private static void tick(ServerTickEvent.Post event) {
		if (done)
			return;
		done = true;
		MinecraftServer server = event.getServer();
		boolean restart = "restart".equals(MODE);
		List<String> failures = new ArrayList<>();
		if (DeepVoidConfigConfiguration.PLACECULTTEMPLE.get() && PortUtil.rule(server.overworld(), TheDeepVoidModGameRules.SPAWN_HOLE_STRUCTURE.get())) {
			int y = (int) Math.floor(DeepVoidConfigConfiguration.HOLESTRUCTUREY.get());
			if (DeepVoidConfigConfiguration.OLDHOLESTRUCTURE.get())
				check(server, Level.OVERWORLD, "void_cult_temple", new BlockPos(-8, y, -8), restart, failures);
			else
				check(server, Level.OVERWORLD, "cult_temple_noair3", new BlockPos(-12, y, -12), restart, failures);
		} else {
			TheDeepVoidMod.LOGGER.info("[servertest] cult temple: off in the config or the game rule");
		}
		check(server, dimension("deep_void"), "weaver_sepulcher_nogates", new BlockPos(-40, 1, -40), restart, failures);
		check(server, dimension("the_pit"), "the_pit_7", new BlockPos(0, 0, 0), restart, failures);
		TheDeepVoidModVariables.MapVariables vars = TheDeepVoidModVariables.MapVariables.get(server.overworld());
		TheDeepVoidMod.LOGGER.info("[servertest] map variables: CultTemplePlaced={} WeaverTemplePlaced={} pitPlaced={}", vars.CultTemplePlaced, vars.WeaverTemplePlaced, vars.pitPlaced);
		if (!vars.WeaverTemplePlaced || !vars.pitPlaced || !vars.CultTemplePlaced && DeepVoidConfigConfiguration.PLACECULTTEMPLE.get())
			failures.add("map variables");
		durability(failures);
		blockSounds(server, failures);
		terrain(server, "deep_void", failures);
		terrain(server, "the_pit", failures);
		biomes(server, failures);
		fluid(server, "liquid_void", 7, failures);
		fluid(server, "liquid_ichor", 6, failures);
		if (failures.isEmpty())
			TheDeepVoidMod.LOGGER.info("[servertest] PASS ({})", MODE);
		else
			TheDeepVoidMod.LOGGER.error("[servertest] FAIL ({}): {}", MODE, String.join(", ", failures));
		server.halt(false);
	}

	/**
	 * Issue #8: writes the max damage of every item of the mod (0: not damageable) to {@code durability.txt} in the
	 * server folder; {@code tools/servertest.sh} compares it with {@code tools/durability-expected.txt}, the values of
	 * the original. An item that would break on its first damage (max damage 0) fails here.
	 */
	private static void durability(List<String> failures) {
		List<String> lines = new ArrayList<>();
		for (Item item : BuiltInRegistries.ITEM) {
			String id = BuiltInRegistries.ITEM.getKey(item).toString();
			if (!id.startsWith(TheDeepVoidMod.MODID + ":"))
				continue;
			ItemStack stack = new ItemStack(item);
			boolean damageable = stack.isDamageableItem();
			if (damageable && stack.getMaxDamage() <= 0)
				failures.add(id + " breaks on its first damage");
			lines.add(id.substring(TheDeepVoidMod.MODID.length() + 1) + " " + (damageable ? stack.getMaxDamage() : 0));
		}
		Collections.sort(lines);
		try {
			Files.write(Path.of("durability.txt"), lines);
		} catch (IOException e) {
			failures.add("durability.txt: " + e);
		}
		TheDeepVoidMod.LOGGER.info("[servertest] durability of {} items in durability.txt", lines.size());
	}

	/** 26.4: every block names its sound set by key; a key without data is silent and logs nothing */
	private static void blockSounds(MinecraftServer server, List<String> failures) {
		var sets = server.registryAccess().lookupOrThrow(Registries.BLOCK_SOUND_SET);
		int blocks = 0;
		for (var block : BuiltInRegistries.BLOCK) {
			if (!BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(TheDeepVoidMod.MODID))
				continue;
			blocks++;
			var key = block.defaultBlockState().getSounds();
			if (key.isPresent() && sets.get(key.get()).isEmpty())
				failures.add(BuiltInRegistries.BLOCK.getKey(block) + ": no sound set " + key.get().identifier());
		}
		TheDeepVoidMod.LOGGER.info("[servertest] the sound sets of {} blocks", blocks);
	}

	/** 26.4: the dimension's rock comes from the last rule of its material rule; without it the terrain is air */
	private static void terrain(MinecraftServer server, String dimension, List<String> failures) {
		ServerLevel level = server.getLevel(dimension(dimension));
		if (level == null)
			return;
		int rock = 0, solid = 0, air = 0, bedrock = 0;
		for (int cx = 40; cx < 43; cx++) {
			for (int cz = 40; cz < 43; cz++) {
				var chunk = level.getChunk(cx, cz);
				for (BlockPos pos : BlockPos.betweenClosed(cx * 16, -64, cz * 16, cx * 16 + 15, 63, cz * 16 + 15)) {
					BlockState state = chunk.getBlockState(pos);
					if (state.isAir())
						air++;
					else if (state.is(Blocks.BEDROCK))
						bedrock++;
					else {
						solid++;
						if (state.is(Blocks.DEEPSLATE))
							rock++;
					}
				}
			}
		}
		TheDeepVoidMod.LOGGER.info("[servertest] terrain of {}, y -64..63: {} blocks, {} of them deepslate, {} bedrock, {} air", dimension, solid, rock, bedrock, air);
		if (rock < 9 * 256 * 20)
			failures.add(dimension + ": hollow terrain");
	}

	/** How the Deep Void's biomes share 6 x 6 km: with the overlapping climate ranges of the original (PortBiomeSource) */
	private static void biomes(MinecraftServer server, List<String> failures) {
		ServerLevel level = server.getLevel(dimension("deep_void"));
		if (level == null)
			return;
		var source = level.getChunkSource().getGenerator().getBiomeSource();
		var resolver = source.createUncachedResolver(level.getChunkSource().randomState());
		java.util.Map<String, Integer> shares = new java.util.TreeMap<>();
		for (int x = -768; x < 768; x += 4)
			for (int z = -768; z < 768; z += 4)
				shares.merge(resolver.getNoiseBiome(x, 0, z).unwrapKey().orElseThrow().identifier().getPath(), 1, Integer::sum);
		TheDeepVoidMod.LOGGER.info("[servertest] {} of {} biomes: {}", shares.size(), source.possibleBiomes().size(), shares);
		if (source.possibleBiomes().size() != 16 || shares.size() < 8)
			failures.add("biomes of the Deep Void");
	}

	/** A source of the fluid on a floor: its block state, the flow to its side, the id of its flowing form in older worlds */
	private static void fluid(MinecraftServer server, String name, int beside, List<String> failures) {
		ServerLevel level = server.overworld();
		Identifier id = Identifier.fromNamespaceAndPath(TheDeepVoidMod.MODID, name);
		BlockPos pos = new BlockPos(3, 200, 3);
		level.getChunk(pos);
		for (BlockPos floor : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, -1, 2)))
			level.setBlock(floor, Blocks.STONE.defaultBlockState(), 2);
		level.setBlock(pos, BuiltInRegistries.BLOCK.getValue(id).defaultBlockState(), 2);
		var source = level.getFluidState(pos);
		boolean isSource = source.isSource() && source.getAmount() == 8 && source.is(BuiltInRegistries.FLUID.getValue(id));
		source.tick(level, pos, level.getBlockState(pos));
		var side = level.getFluidState(pos.east());
		boolean flows = side.is(source.getType()) && !side.isSource() && side.getAmount() == beside;
		boolean alias = BuiltInRegistries.FLUID.getValue(Identifier.fromNamespaceAndPath(TheDeepVoidMod.MODID, "flowing_" + name)) == source.getType();
		boolean tags = source.is(net.minecraft.tags.FluidTags.WATER) && source.is(net.minecraft.tags.FluidTags.SWIMMABLE);
		TheDeepVoidMod.LOGGER.info("[servertest] fluid {}: source {}, beside it {} of 8 (expected {}), old flowing id {}, tags {}", name, isSource, side.getAmount(), beside, alias, tags);
		if (!isSource || !flows || !alias || !tags)
			failures.add("fluid " + name);
		for (BlockPos each : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 0, 2)))
			level.setBlock(each, Blocks.AIR.defaultBlockState(), 2);
	}

	private static ResourceKey<Level> dimension(String name) {
		return ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(TheDeepVoidMod.MODID, name));
	}

	/** Compares the template's non-air blocks (block type, rotation NONE, as the procedure places it) with the world */
	private static void check(MinecraftServer server, ResourceKey<Level> dimension, String name, BlockPos origin, boolean restart, List<String> failures) {
		ServerLevel level = server.getLevel(dimension);
		if (level == null) {
			failures.add(name + ": no level " + dimension.identifier());
			return;
		}
		StructureTemplate template = level.getStructureTemplateManager().getOrEmpty(Identifier.fromNamespaceAndPath(TheDeepVoidMod.MODID, name));
		List<StructureTemplate.StructureBlockInfo> blocks = blocks(template);
		int total = 0, found = 0;
		BlockPos mark = null;
		for (StructureTemplate.StructureBlockInfo info : blocks) {
			if (info.state().isAir())
				continue;
			BlockPos pos = origin.offset(info.pos());
			if (mark == null && !info.state().is(MARK.getBlock())) {
				mark = pos;
				if (restart)
					continue; // the glass of the first run
			}
			total++;
			if (level.getBlockState(pos).is(info.state().getBlock()))
				found++;
		}
		boolean placed = total > 0 && found >= total * 0.95;
		String marked = "";
		if (mark != null && restart) {
			boolean kept = level.getBlockState(mark).is(MARK.getBlock());
			marked = kept ? ", the glass of the first run is there (not placed again)" : ", the glass of the first run is gone (placed again)";
			if (!kept)
				failures.add(name + " placed again");
		} else if (mark != null && placed) {
			level.setBlock(mark, MARK, 3);
		}
		TheDeepVoidMod.LOGGER.info("[servertest] {} in {} at {} {} {}: {} of {} blocks{}", name, dimension.identifier(), origin.getX(), origin.getY(), origin.getZ(), found, total, marked);
		if (!placed)
			failures.add(name + " missing (" + found + " of " + total + ")");
	}

	/** The template's blocks: its palettes are private, and the list is the only field of type List<Palette> */
	@SuppressWarnings("unchecked")
	private static List<StructureTemplate.StructureBlockInfo> blocks(StructureTemplate template) {
		try {
			for (Field field : StructureTemplate.class.getDeclaredFields()) {
				if (field.getGenericType() instanceof ParameterizedType type && type.getActualTypeArguments()[0] == StructureTemplate.Palette.class) {
					field.setAccessible(true);
					List<StructureTemplate.Palette> palettes = (List<StructureTemplate.Palette>) field.get(template);
					return palettes.isEmpty() ? List.of() : palettes.get(0).blocks();
				}
			}
		} catch (ReflectiveOperationException e) {
			TheDeepVoidMod.LOGGER.error("[servertest] template palettes", e);
		}
		return List.of();
	}
}
