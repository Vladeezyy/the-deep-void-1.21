
package net.sombrius.thedeepvoid.block;

import net.sombrius.thedeepvoid.port.PortBlockSounds;

import net.sombrius.thedeepvoid.procedures.TeethTrapEntityWalksOnTheBlockProcedure;


import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;

public class TeethTrapBlock extends Block {
	public TeethTrapBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().instrument(NoteBlockInstrument.BASEDRUM)
				.sound(PortBlockSounds.ACTIVE_FLESH_BLOCK)
				.strength(1f, 4f).friction(0.7f));
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 15;
	}

	@Override
	public void stepOn(Level world, BlockPos pos, BlockState blockstate, Entity entity) {
		super.stepOn(world, pos, blockstate, entity);
		TeethTrapEntityWalksOnTheBlockProcedure.execute(world, pos.getX(), pos.getY(), pos.getZ(), entity);
	}
}
