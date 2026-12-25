
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.sombrius.thedeepvoid.procedures.FlailExecutionerSpawnerActiveOnTickUpdateProcedure;

public class FlailExecutionerSpawnerActiveBlock extends IronBarsBlock {
	public FlailExecutionerSpawnerActiveBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().sound(BlockSoundSets.METAL).strength(-1, 3600000).requiresCorrectToolForDrops().pushReaction(PushReaction.IMMOVEABLE));
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 0;
	}

	@Override
	public void onPlace(BlockState blockstate, Level world, BlockPos pos, BlockState oldState, boolean moving) {
		super.onPlace(blockstate, world, pos, oldState, moving);
		world.scheduleTick(pos, this, 10);
	}

	@Override
	public void tick(BlockState blockstate, ServerLevel world, BlockPos pos, RandomSource random) {
		super.tick(blockstate, world, pos, random);
		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
		FlailExecutionerSpawnerActiveOnTickUpdateProcedure.execute(world, x, y, z);
		world.scheduleTick(pos, this, 10);
	}
}
