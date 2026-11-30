package net.sombrius.thedeepvoid.port.bus;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public abstract class LivingDamageEvent extends LivingEvent {
	private final DamageSource source;

	protected LivingDamageEvent(LivingEntity entity, DamageSource source) {
		super(entity);
		this.source = source;
	}

	public DamageSource getSource() {
		return this.source;
	}

	/** After damage reached the entity's health (server): blocked, cooldown-ignored and fully absorbed hits never get here */
	public static class Post extends LivingDamageEvent {
		private final float newDamage;

		public Post(LivingEntity entity, DamageSource source, float newDamage) {
			super(entity, source);
			this.newDamage = newDamage;
		}

		public float getNewDamage() {
			return this.newDamage;
		}
	}
}
