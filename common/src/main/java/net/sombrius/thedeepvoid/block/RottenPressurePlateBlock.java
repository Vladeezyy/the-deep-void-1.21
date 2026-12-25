
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public class RottenPressurePlateBlock extends PressurePlateBlock {
	public RottenPressurePlateBlock() {
		super(BlockSetType.DEFAULT_WOOD, net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.BASALT).strength(2.2f, 16f).dynamicShape().forceSolidOn());
	}
}
