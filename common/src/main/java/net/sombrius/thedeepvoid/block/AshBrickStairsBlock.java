
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class AshBrickStairsBlock extends StairBlock {
	public AshBrickStairsBlock() {
		super(Blocks.AIR.defaultBlockState(), net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().sound(BlockSoundSets.SOUL_SOIL).strength(1.2f, 0f).dynamicShape());
	}

	@Override
	public float getExplosionResistance() {
		return 0f;
	}
}
