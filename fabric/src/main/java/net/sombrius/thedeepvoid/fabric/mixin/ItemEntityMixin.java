package net.sombrius.thedeepvoid.fabric.mixin;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

import net.sombrius.thedeepvoid.port.bus.ItemEntityPickupEvent;
import net.sombrius.thedeepvoid.port.bus.ModBus;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge's ItemEntityPickupEvent.Pre (server) and items that float in the mod's fluids */
@Mixin(ItemEntity.class)
abstract class ItemEntityMixin {
	@Inject(method = "playerTouch", at = @At("HEAD"))
	private void deepvoid$pickup(Player player, CallbackInfo ci) {
		ItemEntity self = (ItemEntity) (Object) this;
		if (!self.level().isClientSide())
			ModBus.post(new ItemEntityPickupEvent.Pre(player, self));
	}

	/** 26.4: isInWater() is only minecraft:water, not the tag; an item floats in every fluid of the tag, as up to 26.3 (vanilla then asks for the height in the tag) */
	@ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;isInWater()Z"))
	private boolean deepvoid$floatInModFluids(boolean inWater) {
		return inWater || ((ItemEntity) (Object) this).getFluidHeight(FluidTags.WATER) > 0;
	}
}
