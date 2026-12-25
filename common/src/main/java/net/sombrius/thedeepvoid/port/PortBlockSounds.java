package net.sombrius.thedeepvoid.port;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

import net.sombrius.thedeepvoid.TheDeepVoidMod;

/** The mod's block sounds. 26.4: a sound set is data (data/the_deep_void/block_sound_set), a block has its key */
public final class PortBlockSounds {
	public static final ResourceKey<BlockSoundSet> ACTIVE_FLESH_BLOCK = key("active_flesh_block");
	public static final ResourceKey<BlockSoundSet> BLOCK_OF_GOO = key("block_of_goo");
	public static final ResourceKey<BlockSoundSet> BLUE_FIRE = key("blue_fire");
	public static final ResourceKey<BlockSoundSet> BONE_CRAWLER_EGG = key("bone_crawler_egg");
	public static final ResourceKey<BlockSoundSet> BONE_SPIKES = key("bone_spikes");
	public static final ResourceKey<BlockSoundSet> GORE_STEMS = key("gore_stems");
	public static final ResourceKey<BlockSoundSet> LAVENDITE_ORE = key("lavendite_ore");
	public static final ResourceKey<BlockSoundSet> PEEPING_STEM = key("peeping_stem");
	public static final ResourceKey<BlockSoundSet> TWISTING_VINES = key("twisting_vines");

	private PortBlockSounds() {
	}

	private static ResourceKey<BlockSoundSet> key(String name) {
		return ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(TheDeepVoidMod.MODID, name));
	}
}
