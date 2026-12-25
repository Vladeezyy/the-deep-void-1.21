
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.sombrius.thedeepvoid.init.TheDeepVoidModBlocks;
import net.sombrius.thedeepvoid.procedures.AncientPotAdditionalPlacinggrowthConditionProcedure;
import net.sombrius.thedeepvoid.procedures.AncientPotPlantDestroyedByPlayerProcedure;

public class AncientPotBlock extends FlowerBlock implements net.sombrius.thedeepvoid.port.PortBlockHooks.DestroyedByPlayer {
	public AncientPotBlock() {
		super(MobEffects.SPEED, 0,
				net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().mapColor(MapColor.PLANT).sound(BlockSoundSets.DECORATED_POT).strength(0f, 1f).noOcclusion().dynamicShape().offsetType(BlockBehaviour.OffsetType.NONE).pushReaction(PushReaction.POPPED));
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		Vec3 offset = state.getOffset(pos);
		return Shapes.or(box(3, 0, 3, 13, 10, 13), box(5, 10, 5, 11, 11, 11), box(4, 11, 4, 12, 12, 12)).move(offset.x, offset.y, offset.z);
	}

	@Override
	public boolean mayPlaceOn(BlockState groundState, BlockGetter worldIn, BlockPos pos) {
		boolean additionalCondition = true;
		if (worldIn instanceof LevelAccessor world) {
			int x = pos.getX();
			int y = pos.getY() + 1;
			int z = pos.getZ();
			BlockState blockstate = world.getBlockState(pos.above());
			additionalCondition = AncientPotAdditionalPlacinggrowthConditionProcedure.execute(y);
		}
		return (groundState.is(Blocks.DEEPSLATE) || groundState.is(Blocks.TUFF) || groundState.is(TheDeepVoidModBlocks.ANCIENT_DEEPSLATE.get()) || groundState.is(TheDeepVoidModBlocks.BLOCK_OF_BONE_PILE.get())
				|| groundState.is(TheDeepVoidModBlocks.MOSSY_BONE_PILE.get()) || groundState.is(TheDeepVoidModBlocks.BLOCK_OF_SKULL_PILE.get()) || groundState.is(TheDeepVoidModBlocks.COBBLED_ANCIENT_DEEPSLATE.get())
				|| groundState.is(TheDeepVoidModBlocks.ANCIENT_DEEPSLATE_BRICKS.get()) || groundState.is(TheDeepVoidModBlocks.SMOOTH_ANCIENT_DEEPSLATE.get()) || groundState.is(TheDeepVoidModBlocks.CRUMBLING_DEEPSLATE.get())
				|| groundState.is(TheDeepVoidModBlocks.CRACKED_ANCIENT_DEEPSLATE_BRICKS.get()) || groundState.is(TheDeepVoidModBlocks.ROTTEN_ANCIENT_DEEPSLATE_BRICKS.get()) || groundState.is(TheDeepVoidModBlocks.INSCRIBED_ANCIENT_DEEPSLATE.get())
				|| groundState.is(TheDeepVoidModBlocks.CHISELED_ANCIENT_DEEPSLATE_BRICKS.get())) && additionalCondition;
	}

	@Override
	public boolean canSurvive(BlockState blockstate, LevelReader worldIn, BlockPos pos) {
		BlockPos blockpos = pos.below();
		BlockState groundState = worldIn.getBlockState(blockpos);
		return this.mayPlaceOn(groundState, worldIn, blockpos);
	}


	public boolean onDestroyedByPlayer(BlockState blockstate, Level world, BlockPos pos, Player entity, boolean willHarvest, FluidState fluid) {
		boolean retval = net.sombrius.thedeepvoid.port.PortUtil.destroyedByPlayer(world, pos, fluid);
		AncientPotPlantDestroyedByPlayerProcedure.execute(world, pos.getX(), pos.getY(), pos.getZ());
		return retval;
	}
}
