
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.sombrius.thedeepvoid.procedures.UmbriumOreAdditionalHarvestConditionProcedure;

public class BlockOfUmbriumBlock extends Block {
	public BlockOfUmbriumBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().sound(BlockSoundSets.NETHERITE_BLOCK).strength(25f, 6f).requiresCorrectToolForDrops().pushReaction(PushReaction.IMMOVEABLE));
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 15;
	}

		public boolean canHarvestBlock(BlockState state, BlockGetter world, BlockPos pos, Player player) {
		return player.hasCorrectToolForDrops(state) && UmbriumOreAdditionalHarvestConditionProcedure.execute(player);
	}
}
