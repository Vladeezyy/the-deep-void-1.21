package net.sombrius.thedeepvoid.neoforge;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.sombrius.thedeepvoid.init.TheDeepVoidModFluids;

import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.RenderHudEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;

import net.sombrius.thedeepvoid.port.bus.ModBus;
import net.sombrius.thedeepvoid.port.bus.ClientEventIndex;
import net.sombrius.thedeepvoid.port.neo.HasClientExtensions;
import net.sombrius.thedeepvoid.port.PortUtil;
import net.sombrius.thedeepvoid.port.PortClient;
import net.sombrius.thedeepvoid.port.PortArmPoses;
import net.sombrius.thedeepvoid.port.ArmPoses;
import net.sombrius.thedeepvoid.init.TheDeepVoidModMobEffects;
import net.sombrius.thedeepvoid.init.TheDeepVoidModItems;
import net.sombrius.thedeepvoid.TheDeepVoidMod;

import com.mojang.blaze3d.vertex.PoseStack;

/** NeoForge client entry point: the client events posted on {@link ModBus} */
@Mod(value = TheDeepVoidMod.MODID, dist = Dist.CLIENT)
public final class TheDeepVoidNeoForgeClient {
	public TheDeepVoidNeoForgeClient(IEventBus modBus) {
		ClientEventIndex.register();
		PortUtil.clientRegistries = () -> Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.registryAccess();
		PortUtil.clientPlayer = () -> Minecraft.getInstance().player;
		// 26.1: a fluid's layer comes from the transparency of its textures (RegisterFluidModelsEvent)
		PortClient.fluidRenderLayer = (fluid, layer) -> {
		};
		PortArmPoses.poses = name -> switch (name) {
			case "APOSTASY" -> ArmPoses.APOSTASY.getValue();
			case "DOUBLE_BARREL_SHOTGUN" -> ArmPoses.DOUBLE_BARREL_SHOTGUN.getValue();
			case "ELDRITCH_MAW" -> ArmPoses.ELDRITCH_MAW.getValue();
			case "HERESY" -> ArmPoses.HERESY.getValue();
			case "MISANTHROPY" -> ArmPoses.MISANTHROPY.getValue();
			case "PERIL" -> ArmPoses.PERIL.getValue();
			case "PERIL_OFF_HAND" -> ArmPoses.PERIL_OFF_HAND.getValue();
			default -> HumanoidModel.ArmPose.ITEM;
		};

		// Vanilla client maps (ItemProperties, ItemBlockRenderTypes) are not thread safe: run on the main thread, not on FML's parallel worker
		modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> ModBus.post(new net.sombrius.thedeepvoid.port.bus.FMLClientSetupEvent())));
		modBus.addListener(TheDeepVoidNeoForgeClient::registerClientEntries);
		modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> ModBus.post(new net.sombrius.thedeepvoid.port.bus.EntityRenderersEvent.RegisterLayerDefinitions(event::registerLayerDefinition)));
		modBus.addListener((RegisterKeyMappingsEvent event) -> ModBus.post(new net.sombrius.thedeepvoid.port.bus.RegisterKeyMappingsEvent(event::register)));
		modBus.addListener(TheDeepVoidNeoForgeClient::registerClientExtensions);
		modBus.addListener(TheDeepVoidNeoForgeClient::registerFluidModels);

		IEventBus bus = NeoForge.EVENT_BUS;
		// 1.21.2: the JEI recipe types the server sent (port.PortRecipeSync), before JEI reads them
		bus.addListener(net.neoforged.bus.api.EventPriority.HIGH, (net.neoforged.neoforge.client.event.RecipesReceivedEvent event) -> net.sombrius.thedeepvoid.port.PortRecipeSync.setRecipes(event.getRecipeMap()));
		bus.addListener((ClientTickEvent.Pre event) -> ModBus.post(new net.sombrius.thedeepvoid.port.bus.ClientTickEvent.Pre()));
		bus.addListener((ClientTickEvent.Post event) -> ModBus.post(new net.sombrius.thedeepvoid.port.bus.ClientTickEvent.Post()));
		bus.addListener((RenderHudEvent.Pre event) -> ModBus.post(new net.sombrius.thedeepvoid.port.bus.RenderGuiEvent.Pre(event.getGuiGraphics())));
		bus.addListener((ScreenEvent.Render.Post event) -> ModBus.post(new net.sombrius.thedeepvoid.port.bus.ScreenEvent.Render.Post(event.getScreen(), event.getGuiGraphics())));
		bus.addListener((RenderFrameEvent.Post event) -> {
			if (ModBus.hasListeners(net.sombrius.thedeepvoid.port.bus.RenderFrameEvent.Post.class))
				ModBus.post(new net.sombrius.thedeepvoid.port.bus.RenderFrameEvent.Post());
		});
		bus.addListener((ItemTooltipEvent event) -> ModBus
				.post(new net.sombrius.thedeepvoid.port.bus.ItemTooltipEvent(event.getItemStack(), event.getEntity(), event.getToolTip(), event.getFlags(), event.getContext())));
		bus.addListener((ViewportEvent.ComputeFogColor event) -> {
			var ours = new net.sombrius.thedeepvoid.port.bus.ViewportEvent.ComputeFogColor(event.getCamera(), event.getPartialTick(), event.getRed(), event.getGreen(), event.getBlue());
			ModBus.post(ours);
			event.setRed(ours.getRed());
			event.setGreen(ours.getGreen());
			event.setBlue(ours.getBlue());
		});
		bus.addListener((ViewportEvent.RenderFog event) -> ModBus.post(new net.sombrius.thedeepvoid.port.bus.ViewportEvent.RenderFog(event.getCamera(), event.getPartialTick(), event.getType(), event.getFogData())));
	}

	/** The mod's item and effect extensions (port.neo) as NeoForge's, and the fluid types' own */
	/** 26.1: fluid textures are fluid models (1.21.1: the fluid types' client extensions) */
	private static void registerFluidModels(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent event) {
		event.register(TheDeepVoidModFluids.LIQUID_VOID.get(), fluidModel("the_deep_void:block/liquid_void", "the_deep_void:block/liquid_void"));
		event.register(TheDeepVoidModFluids.LIQUID_ICHOR.get(), fluidModel("the_deep_void:block/liquid_ichor_still", "the_deep_void:block/liquid_ichor_flow"));
	}

	private static net.minecraft.client.renderer.block.FluidModel.Unbaked fluidModel(String still, String flowing) {
		return new net.minecraft.client.renderer.block.FluidModel.Unbaked(new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.parse(still)),
				new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.parse(flowing)), null, null);
	}

	private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
		for (var entry : TheDeepVoidModItems.REGISTRY.getEntries()) {
			if (entry.get() instanceof HasClientExtensions.Item item)
				event.registerItem(item(item.clientExtensions()), entry.get());
		}
		for (var entry : TheDeepVoidModMobEffects.REGISTRY.getEntries()) {
			if (entry.get() instanceof HasClientExtensions.Effect effect)
				event.registerMobEffect(effect(effect.clientExtensions()), entry.get());
		}
	}

	private static IClientItemExtensions item(net.sombrius.thedeepvoid.port.neo.IClientItemExtensions ours) {
		return new IClientItemExtensions() {
			@Override
			public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
				return ours.getArmPose(entity, hand, stack);
			}

			@Override
			public boolean applyCustomHandTransform(PoseStack poseStack, net.minecraft.client.renderer.state.level.PlayerRenderState playerState, HumanoidArm arm, ItemStack itemInHand, float partialTick,
					float equipProcess, float swingProcess) {
				// 26.3: a render state; in first person it is the local player's
				LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
				return player != null && ours.applyForgeHandTransform(poseStack, player, arm, itemInHand, partialTick, equipProcess, swingProcess);
			}

			@Override
			public net.minecraft.client.model.Model getHumanoidArmorModel(ItemStack stack, net.minecraft.client.resources.model.EquipmentClientInfo.LayerType layerType, net.minecraft.client.model.Model original) {
				return ours.getHumanoidArmorModel(stack, layerType, original);
			}

			@Override
			public net.minecraft.resources.Identifier getArmorTexture(ItemStack stack, net.minecraft.client.resources.model.EquipmentClientInfo.LayerType type, net.minecraft.client.resources.model.EquipmentClientInfo.Layer layer, net.minecraft.resources.Identifier _default) {
				return ours.getArmorTexture(stack, type, layer, _default);
			}
		};
	}

	private static IClientMobEffectExtensions effect(net.sombrius.thedeepvoid.port.neo.IClientMobEffectExtensions ours) {
		return new IClientMobEffectExtensions() {
			@Override
			public boolean isVisibleInInventory(MobEffectInstance instance) {
				return ours.isVisibleInInventory(instance);
			}

			@Override
			public boolean isVisibleInGui(MobEffectInstance instance) {
				return ours.isVisibleInGui(instance);
			}

			@Override
			public boolean extractInventoryText(MobEffectInstance instance, AbstractContainerScreen<?> screen, GuiGraphicsExtractor guiGraphics, int x, int y, int canvasWidth, int color) {
				return ours.extractInventoryText(instance, screen, guiGraphics, x, y, canvasWidth, color);
			}
		};
	}

	/** 26.4: renderers, particle providers and screens are client registries, filled in RegisterEvent */
	private static void registerClientEntries(RegisterEvent event) {
		if (event.getRegistryKey() == ClientRegistries.ENTITY_RENDERER) {
			ModBus.post(new net.sombrius.thedeepvoid.port.bus.EntityRenderersEvent.RegisterRenderers(new net.sombrius.thedeepvoid.port.bus.EntityRenderersEvent.RegisterRenderers.Sink() {
				@Override
				public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
					event.register(ClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), () -> provider);
				}
			}));
		} else if (event.getRegistryKey() == ClientRegistries.PARTICLE_PROVIDER) {
			ModBus.post(new net.sombrius.thedeepvoid.port.bus.RegisterParticleProvidersEvent(new net.sombrius.thedeepvoid.port.bus.RegisterParticleProvidersEvent.Sink() {
				@Override
				public <T extends ParticleOptions> void register(ParticleType<T> type, ParticleResources.SpriteParticleRegistration<T> registration) {
					event.register(ClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(type), () -> ParticleResources.instantiateSpriteParticleRegistration(type, registration));
				}
			}));
		} else if (event.getRegistryKey() == ClientRegistries.MENU_SCREEN) {
			ModBus.post(new net.sombrius.thedeepvoid.port.bus.RegisterMenuScreensEvent(new net.sombrius.thedeepvoid.port.bus.RegisterMenuScreensEvent.Sink() {
				@Override
				public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> constructor) {
					event.register(ClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type), () -> constructor);
				}
			}));
		} else if (event.getRegistryKey() == ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE) {
			// 1.21.4: MCreator's item properties are one range select property (port.PortItemProperties)
			event.register(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, net.sombrius.thedeepvoid.port.PortItemProperties.ID, () -> net.sombrius.thedeepvoid.port.PortItemProperties.MAP_CODEC);
		}
	}
}
