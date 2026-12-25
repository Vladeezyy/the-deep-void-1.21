package net.sombrius.thedeepvoid.port.neo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;

import net.sombrius.thedeepvoid.port.platform.Platform;

import java.util.function.Supplier;

/**
 * A fluid of the mod. 26.4: the source and the flowing states are one fluid, and what NeoForge's fluid type said
 * (movement, fog, fall distance) is in its properties; what only NeoForge has comes from {@link Platform#fluidProperties}.
 * The fluids swim like water through the tags minecraft:water and minecraft:swimmable.
 */
public abstract class BaseFlowingFluid extends FlowingFluid {
	private final Supplier<? extends LiquidBlock> block;
	private final int slopeFindDistance;
	private final int levelDecreasePerBlock;
	private final int tickRate;
	/** The push of the current (NeoForge's fluid type: motion scale; water: 0.014) */
	private final double flowScale;
	private final boolean convertsToSource;

	protected BaseFlowingFluid(String name, Fluid.Properties properties, Supplier<? extends LiquidBlock> block, int slopeFindDistance, int levelDecreasePerBlock, int tickRate, double flowScale,
			boolean convertsToSource) {
		super(Platform.INSTANCE.fluidProperties(name, properties.soundEvent(SoundEvents.BUCKET_FILL).explosionResistance(100f).drag(0.8f).fallDistanceMultiplier(0f).fogType(FogType.WATER)
				.useCameraPositionForFogDetection().pathfindable()));
		this.block = block;
		this.slopeFindDistance = slopeFindDistance;
		this.levelDecreasePerBlock = levelDecreasePerBlock;
		this.tickRate = tickRate;
		this.flowScale = flowScale;
		this.convertsToSource = convertsToSource;
	}

	@Override
	public double getFlowScale(Level level) {
		return this.flowScale;
	}

	@Override
	protected void entityInside(Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier) {
		effectApplier.apply(InsideBlockEffectType.EXTINGUISH);
	}

	@Override
	protected boolean canConvertToSource(ServerLevel level) {
		return this.convertsToSource;
	}

	@Override
	protected int getSlopeFindDistance(LevelReader level) {
		return this.slopeFindDistance;
	}

	@Override
	protected int getDropOff(LevelReader level) {
		return this.levelDecreasePerBlock;
	}

	@Override
	protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) {
		return direction == Direction.DOWN && !other.is(this);
	}

	@Override
	public int getTickDelay(LevelReader level) {
		return this.tickRate;
	}

	@Override
	protected BlockState createLegacyBlock(FluidState state) {
		return this.block.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
	}
}
