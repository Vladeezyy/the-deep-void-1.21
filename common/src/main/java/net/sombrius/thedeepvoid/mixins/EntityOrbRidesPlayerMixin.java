package net.sombrius.thedeepvoid.mixins;

import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

import net.sombrius.thedeepvoid.entity.SoulOrbEntity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;

/**
 * Port (issue #6): since 1.21.11 the server seats nothing on an entity type that is not saved, a player included, so a
 * picked up Soul Orb rode the player on the client only; on the server it stayed where it was and vanished from the
 * player's view a few blocks later. The orb rides the player that carries it, as in the original (1.20.1).
 */
@Mixin(Entity.class)
public abstract class EntityOrbRidesPlayerMixin {
	@Redirect(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityType;canSerialize()Z"))
	private boolean deepvoid$orbRidesPlayer(EntityType<?> vehicleType) {
		return vehicleType.canSerialize() || (Object) this instanceof SoulOrbEntity;
	}
}
