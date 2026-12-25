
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
import net.sombrius.thedeepvoid.procedures.LiquidIchorCheckBelowProcedure;

public class LiquidIchorFluid extends BaseFlowingFluid {
	public LiquidIchorFluid() {
		super("liquid_ichor", Fluid.Properties.of().bucketItem(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TheDeepVoidMod.MODID, "liquid_ichor_bucket"))),
				() -> (LiquidBlock) TheDeepVoidModBlocks.LIQUID_ICHOR.get(), 2, 2, 7, 0.007, false);
	}

	@Override
	public ParticleOptions getDripParticle() {
		return (SimpleParticleType) (TheDeepVoidModParticleTypes.AMBROSIA_DROPLET.get());
	}

	@Override
	protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState blockstate) {
		LiquidIchorCheckBelowProcedure.execute(world, pos.getX(), pos.getY(), pos.getZ());
	}
}
