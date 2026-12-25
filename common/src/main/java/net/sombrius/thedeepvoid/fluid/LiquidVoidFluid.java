
package net.sombrius.thedeepvoid.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.sombrius.thedeepvoid.TheDeepVoidMod;
import net.sombrius.thedeepvoid.port.neo.BaseFlowingFluid;
import net.sombrius.thedeepvoid.init.TheDeepVoidModBlocks;
import net.sombrius.thedeepvoid.init.TheDeepVoidModParticleTypes;
import net.sombrius.thedeepvoid.procedures.LiquidVoidCheckBelowProcedure;

public class LiquidVoidFluid extends BaseFlowingFluid {
	public LiquidVoidFluid() {
		super("liquid_void", Fluid.Properties.of().bucketItem(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TheDeepVoidMod.MODID, "liquid_void_bucket"))),
				() -> (LiquidBlock) TheDeepVoidModBlocks.LIQUID_VOID.get(), 4, 1, 2, -0.021, true);
	}

	@Override
	public ParticleOptions getDripParticle() {
		return (SimpleParticleType) (TheDeepVoidModParticleTypes.DARK_TEAR.get());
	}

	@Override
	protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState blockstate) {
		LiquidVoidCheckBelowProcedure.execute(world, pos.getX(), pos.getY(), pos.getZ());
	}
}
