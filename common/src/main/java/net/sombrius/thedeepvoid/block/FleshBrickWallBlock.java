
package net.sombrius.thedeepvoid.block;

import net.sombrius.thedeepvoid.port.PortBlockSounds;

import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class FleshBrickWallBlock extends WallBlock {
	public FleshBrickWallBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps()
				.sound(PortBlockSounds.ACTIVE_FLESH_BLOCK)
				.strength(1f, 4f).friction(0.7f).dynamicShape().forceSolidOn());
	}
}
