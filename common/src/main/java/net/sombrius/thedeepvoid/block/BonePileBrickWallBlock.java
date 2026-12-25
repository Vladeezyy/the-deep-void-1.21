
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BonePileBrickWallBlock extends WallBlock {
	public BonePileBrickWallBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().sound(BlockSoundSets.BONE_BLOCK).strength(0.8f, 8f).dynamicShape().forceSolidOn());
	}
}
