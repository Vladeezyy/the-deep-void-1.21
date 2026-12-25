
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public class CinnabarMonolithStoneWallBlock extends WallBlock {
	public CinnabarMonolithStoneWallBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().instrument(NoteBlockInstrument.BASEDRUM).sound(BlockSoundSets.NETHER_BRICKS).strength(5f, 8f).requiresCorrectToolForDrops().dynamicShape().forceSolidOn());
	}
}
