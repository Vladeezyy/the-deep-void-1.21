package net.sombrius.thedeepvoid.port;

import net.sombrius.thedeepvoid.item.MisanthropyItem;
import net.sombrius.thedeepvoid.item.HeresyItem;
import net.sombrius.thedeepvoid.item.EldritchMawItem;
import net.sombrius.thedeepvoid.item.DoubleBarrelShotgunItem;
import net.sombrius.thedeepvoid.item.ApostasyItem;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

/**
 * The guns whose first person model draws both of the player's arms: the off hand is not drawn next to them (it was a third
 * arm). Peril is not one of them: it is held in one hand, and with Akimbo the other hand holds the second Peril.
 */
public final class TwoHandedGuns {
	private TwoHandedGuns() {
	}

	public static boolean is(ItemStack stack) {
		Item item = stack.getItem();
		return item instanceof HeresyItem || item instanceof ApostasyItem || item instanceof MisanthropyItem || item instanceof EldritchMawItem || item instanceof DoubleBarrelShotgunItem;
	}
}
