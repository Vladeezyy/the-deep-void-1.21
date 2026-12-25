package net.sombrius.thedeepvoid.port.neo;

import net.minecraft.core.HolderGetter;

import net.minecraft.nbt.Tag;

/** Saved to and loaded from a tag (NeoForge's interface) */
public interface INBTSerializable<T extends Tag> {
	T serializeNBT(HolderGetter.Provider provider);

	void deserializeNBT(HolderGetter.Provider provider, T nbt);
}
