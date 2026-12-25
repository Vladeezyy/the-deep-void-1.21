
package net.sombrius.thedeepvoid.block;

import net.sombrius.thedeepvoid.port.PortBlockSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class MeltedGooSlabBlock extends SlabBlock {
	public MeltedGooSlabBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps()
				.sound(PortBlockSounds.BLOCK_OF_GOO)
				.strength(0.8f, 1f).dynamicShape());
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 4;
	}
}
