
package net.sombrius.thedeepvoid.block;

import net.sombrius.thedeepvoid.port.PortBlockSounds;

import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class EyeFleshBrickSlabBlock extends SlabBlock {
	public EyeFleshBrickSlabBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps()
				.sound(PortBlockSounds.ACTIVE_FLESH_BLOCK)
				.strength(1f, 4f).friction(0.7f).dynamicShape());
	}
}
