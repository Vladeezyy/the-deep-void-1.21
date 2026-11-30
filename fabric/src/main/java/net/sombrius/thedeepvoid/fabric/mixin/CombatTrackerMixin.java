package net.sombrius.thedeepvoid.fabric.mixin;

import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.sombrius.thedeepvoid.port.bus.LivingDamageEvent;
import net.sombrius.thedeepvoid.port.bus.ModBus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * NeoForge's LivingDamageEvent.Post. LivingEntity's and Player's actuallyHurt record the damage that reaches health
 * (after armor, effects and absorption, never 0) right before setting it; blocked hits and hits ignored by the hurt
 * cooldown never get here.
 */
@Mixin(CombatTracker.class)
abstract class CombatTrackerMixin {
	@Shadow
	@Final
	private LivingEntity mob;

	@Inject(method = "recordDamage", at = @At("TAIL"))
	private void deepvoid$damagePost(DamageSource source, float damage, CallbackInfo ci) {
		if (!this.mob.level().isClientSide())
			ModBus.post(new LivingDamageEvent.Post(this.mob, source, damage));
	}
}
