
package net.sombrius.thedeepvoid.block;

import net.sombrius.thedeepvoid.port.PortBlockSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class MeltedGooStairsBlock extends StairBlock {
	public MeltedGooStairsBlock() {
		super(Blocks.AIR.defaultBlockState(),
				net.sombrius.thedeepvoid.port.platform.Registrar.blockProps()
						.sound(PortBlockSounds.BLOCK_OF_GOO)
						.strength(0.8f, 1f).dynamicShape());
	}

	@Override
	public float getExplosionResistance() {
		return 1f;
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 4;
	}
}
