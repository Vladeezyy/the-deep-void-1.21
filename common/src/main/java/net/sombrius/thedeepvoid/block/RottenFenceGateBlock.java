
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;

public class RottenFenceGateBlock extends FenceGateBlock {
	public RottenFenceGateBlock() {
		super(WoodType.OAK, net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().ignitedByLava().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.COLOR_GRAY).sound(BlockSoundSets.BASALT).strength(2.2f, 16f).dynamicShape().forceSolidOn());
	}
}
