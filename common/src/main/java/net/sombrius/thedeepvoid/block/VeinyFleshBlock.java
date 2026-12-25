
package net.sombrius.thedeepvoid.block;

import net.sombrius.thedeepvoid.port.PortBlockSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.sombrius.thedeepvoid.init.TheDeepVoidModBlocks;

public class VeinyFleshBlock extends Block {
	public VeinyFleshBlock() {
		super(net.sombrius.thedeepvoid.port.platform.Registrar.blockProps()
				.sound(PortBlockSounds.ACTIVE_FLESH_BLOCK)
				.strength(1f, 4f).friction(0.7f).speedFactor(0.9f));
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 15;
	}

	@Override
	public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(TheDeepVoidModBlocks.FLESH_BLOCK.get());
	}
}
