
package net.sombrius.thedeepvoid.block;

import net.sombrius.thedeepvoid.port.PortBlockSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

public class AmbrosialFleshBlockBlock extends Block {
	public AmbrosialFleshBlockBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.TERRACOTTA_ORANGE)
				.sound(PortBlockSounds.ACTIVE_FLESH_BLOCK)
				.strength(1f, 4f).friction(0.7f).speedFactor(0.9f));
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 15;
	}
}
