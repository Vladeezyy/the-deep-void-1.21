
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class HardFleshSlabBlock extends SlabBlock {
	public HardFleshSlabBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().sound(BlockSoundSets.PACKED_MUD).strength(10f, 8f).friction(0.7f).dynamicShape());
	}
}
