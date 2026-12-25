
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

public class RottenStairsBlock extends StairBlock {
	public RottenStairsBlock() {
		super(Blocks.AIR.defaultBlockState(), net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().ignitedByLava().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.COLOR_GRAY).sound(BlockSoundSets.BASALT).strength(2.2f, 16f).dynamicShape());
	}

	@Override
	public float getExplosionResistance() {
		return 16f;
	}
}
