
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class BlockOfSoulFusedIngotsBlock extends Block {
	public BlockOfSoulFusedIngotsBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().sound(BlockSoundSets.NETHERITE_BLOCK).strength(3.5f, 5f).requiresCorrectToolForDrops().emissiveRendering(bs -> true));
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 15;
	}
}
