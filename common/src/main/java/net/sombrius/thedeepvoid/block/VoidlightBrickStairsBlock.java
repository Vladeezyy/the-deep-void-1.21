
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class VoidlightBrickStairsBlock extends StairBlock {
	public VoidlightBrickStairsBlock() {
		super(Blocks.AIR.defaultBlockState(), net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().sound(BlockSoundSets.SHROOMLIGHT).strength(1f, 2f).lightLevel(s -> 6).dynamicShape());
	}

	@Override
	public float getExplosionResistance() {
		return 2f;
	}
}
