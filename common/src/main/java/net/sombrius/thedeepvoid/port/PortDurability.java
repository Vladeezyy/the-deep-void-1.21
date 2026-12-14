package net.sombrius.thedeepvoid.port;

import net.sombrius.thedeepvoid.port.bus.ModifyDefaultComponentsEvent;
import net.sombrius.thedeepvoid.port.bus.ModBus;
import net.sombrius.thedeepvoid.port.bus.EventPriority;
import net.sombrius.thedeepvoid.TheDeepVoidMod;

import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;

/**
 * Durability 0 meant "not damageable" in 1.20.1 ({@code isDamageableItem()} was {@code maxDamage > 0}): the original
 * writes it for the Soul Wings, the Sentient armor, the Tombstone, the Coffin and other unbreakable items. Since 1.20.5
 * an item with a {@code max_damage} component of 0 breaks on its first damage (issue #8). Removes that component from
 * every item of the mod whose default is 0 or less, so these items are unbreakable again as in the original.
 */
public final class PortDurability {
	private PortDurability() {
	}

	/** Called from {@link TheDeepVoidMod#init()} */
	public static void register() {
		ModBus.add(ModifyDefaultComponentsEvent.class, EventPriority.NORMAL, PortDurability::modify);
	}

	private static void modify(ModifyDefaultComponentsEvent event) {
		for (Item item : BuiltInRegistries.ITEM) {
			if (!TheDeepVoidMod.MODID.equals(BuiltInRegistries.ITEM.getKey(item).getNamespace()))
				continue;
			// 26.x: the components are bound after this event, so the patch reads the value it changes
			event.modify(item, builder -> {
				Integer max = builder.get(DataComponents.MAX_DAMAGE);
				if (max != null && max <= 0)
					builder.remove(DataComponents.MAX_DAMAGE);
			});
		}
	}
}
