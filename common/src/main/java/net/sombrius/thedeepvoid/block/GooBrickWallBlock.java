
package net.sombrius.thedeepvoid.block;

import net.sombrius.thedeepvoid.port.PortBlockSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class GooBrickWallBlock extends WallBlock {
	public GooBrickWallBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps()
				.sound(PortBlockSounds.BLOCK_OF_GOO)
				.strength(0.8f, 1f).dynamicShape().forceSolidOn());
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 4;
	}
}
