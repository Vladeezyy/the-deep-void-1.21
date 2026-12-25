package net.sombrius.thedeepvoid.port;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;

import net.sombrius.thedeepvoid.TheDeepVoidMod;
import net.sombrius.thedeepvoid.port.platform.Registrar;
import net.sombrius.thedeepvoid.procedures.SulfurTntDispensedOnDispenseAttemptWithResultProcedure;

import java.util.List;

/**
 * What a dispenser does with the mod's items. 26.4: the behavior type is registered, the list an item has is data
 * (data/the_deep_void/dispense_behavior).
 */
public final class PortDispenseBehaviors {
	public static final Registrar<MapCodec<? extends DispenseBehavior>> REGISTRY = Registrar.create(Registries.DISPENSE_BEHAVIOR_TYPE, TheDeepVoidMod.MODID);
	public static final ResourceKey<List<DispenseBehavior>> SULFUR_TNT = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(TheDeepVoidMod.MODID, "sulfur_tnt"));

	static {
		REGISTRY.register("spawn_sulfur_tnt", () -> SpawnSulfurTnt.MAP_CODEC);
	}

	private PortDispenseBehaviors() {
	}

	private static final class SpawnSulfurTnt implements DispenseBehavior {
		private static final MapCodec<SpawnSulfurTnt> MAP_CODEC = MapCodec.unit(new SpawnSulfurTnt());

		@Override
		public DispenseResult execute(BlockSource source, ItemStack stack) {
			BlockPos pos = source.pos();
			SulfurTntDispensedOnDispenseAttemptWithResultProcedure.execute(source.level(), pos.getX(), pos.getY(), pos.getZ());
			stack.shrink(1);
			return DispenseResult.success(stack);
		}

		@Override
		public MapCodec<SpawnSulfurTnt> codec() {
			return MAP_CODEC;
		}
	}
}
