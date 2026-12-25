
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

public class RottenTrapdoorBlock extends TrapDoorBlock {
	public RottenTrapdoorBlock() {
		super(BlockSetType.DEFAULT_WOOD,
				net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().ignitedByLava().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.COLOR_GRAY).sound(BlockSoundSets.BASALT).strength(2.2f, 16f).noOcclusion().isRedstoneConductor((bs, br, bp) -> false).dynamicShape());
	}
}
