package net.sombrius.thedeepvoid.port;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.NoiseBiomeResolver;

import net.sombrius.thedeepvoid.TheDeepVoidMod;
import net.sombrius.thedeepvoid.port.platform.Registrar;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

/**
 * The biome source of the Deep Void: vanilla's multi_noise with a list whose climate ranges overlap. 26.4 refuses such
 * a list ("Entries 0 and 1 overlap in all noise parameters"), and nearly all 16 biomes of the original overlap; some
 * differ in one bound only, so any order between them (different offsets) would all but remove a biome. The lookup itself
 * still works as before, so this only reads the list without the check and leaves the rest to vanilla's source.
 */
public final class PortBiomeSource extends BiomeSource {
	private static final Codec<Pair<Climate.ParameterPoint, Holder<Biome>>> ENTRY = RecordCodecBuilder.create(i -> i.group(
			Climate.ParameterPoint.CODEC.fieldOf("parameters").forGetter(Pair::getFirst),
			Biome.CODEC.fieldOf("biome").forGetter(Pair::getSecond)).apply(i, Pair::of));
	public static final MapCodec<PortBiomeSource> CODEC = ExtraCodecs.nonEmptyList(ENTRY.listOf()).fieldOf("biomes").xmap(PortBiomeSource::new, source -> source.biomes);
	public static final Registrar<MapCodec<? extends BiomeSource>> REGISTRY = Registrar.create(Registries.BIOME_SOURCE, TheDeepVoidMod.MODID);

	static {
		REGISTRY.register("overlapping_multi_noise", () -> CODEC);
	}

	private final List<Pair<Climate.ParameterPoint, Holder<Biome>>> biomes;
	private final MultiNoiseBiomeSource source;

	private PortBiomeSource(List<Pair<Climate.ParameterPoint, Holder<Biome>>> biomes) {
		this.biomes = biomes;
		this.source = MultiNoiseBiomeSource.createFromList(new Climate.ParameterList<>(biomes));
	}

	@Override
	protected MapCodec<PortBiomeSource> codec() {
		return CODEC;
	}

	@Override
	protected Stream<Holder<Biome>> collectPossibleBiomes() {
		return this.biomes.stream().map(Pair::getSecond);
	}

	@Override
	public NoiseBiomeResolver createResolver(Climate.Sampler sampler) {
		return this.source.createResolver(sampler);
	}

	@Override
	public NoiseBiomeResolver createResolverForChunk(Climate.Sampler sampler, int minQuartX, int minQuartY, int minQuartZ, int quartSizeX, int quartSizeY, int quartSizeZ) {
		return this.source.createResolverForChunk(sampler, minQuartX, minQuartY, minQuartZ, quartSizeX, quartSizeY, quartSizeZ);
	}

	@Override
	public void addDebugInfo(BiConsumer<String, String> addFact, BlockPos feetPos, Climate.Sampler sampler) {
		this.source.addDebugInfo(addFact, feetPos, sampler);
	}
}
