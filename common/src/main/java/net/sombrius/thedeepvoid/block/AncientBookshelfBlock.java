
package net.sombrius.thedeepvoid.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public class AncientBookshelfBlock extends Block {
	public AncientBookshelfBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.WOOD).strength(1.2f, 10f));
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 15;
	}

	public float getEnchantPowerBonus(BlockState state, LevelReader world, BlockPos pos) {
		return 3f;
	}
}
