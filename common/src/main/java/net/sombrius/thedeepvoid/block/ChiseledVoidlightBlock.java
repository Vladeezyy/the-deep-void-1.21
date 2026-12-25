
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ChiseledVoidlightBlock extends Block {
	public ChiseledVoidlightBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().sound(BlockSoundSets.SHROOMLIGHT).strength(1f, 2f).lightLevel(s -> 6));
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 15;
	}
}
