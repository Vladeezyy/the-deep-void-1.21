package net.sombrius.thedeepvoid.mixins;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;

import net.sombrius.thedeepvoid.port.TwoHandedGuns;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.player.AbstractClientPlayer;

import com.mojang.blaze3d.vertex.PoseStack;

/** First person: a gun held in both hands hides the off hand and its item ({@link TwoHandedGuns}). */
@Mixin(ItemInHandRenderer.class)
public abstract class OffhandBehindGunMixin {
	/** The item being drawn, not the one just selected: the off hand comes back once the gun is lowered */
	@Shadow
	private ItemStack mainHandItem;

	@Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
	private void deepvoid$hideOffhand(AbstractClientPlayer player, float partialTicks, float pitch, InteractionHand hand, float swingProgress, ItemStack stack, float equippedProgress, PoseStack poseStack,
			SubmitNodeCollector buffer, int combinedLight, CallbackInfo ci) {
		if (hand == InteractionHand.OFF_HAND && TwoHandedGuns.is(this.mainHandItem))
			ci.cancel();
	}
}
