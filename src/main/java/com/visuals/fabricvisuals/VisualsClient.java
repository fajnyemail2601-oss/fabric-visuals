package com.visuals.fabricvisuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import org.lwjgl.glfw.GLFW;

public class VisualsClient implements ClientModInitializer {
	public static final String MOD_ID = "fabricvisuals";

	/** Klawisz otwierajacy menu (domyslnie K). */
	public static KeyMapping OPEN_KEY;

	/**
	 * "Wirtualny" klawisz bez przypisania. Menu ustawia go programowo, a modele przedmiotow
	 * (assets/minecraft/items/*_sword.json) reaguja na niego warunkiem keybind_down,
	 * dzieki czemu przycisk w menu przelacza skin noza.
	 */
	public static KeyMapping KNIFE_KEY;

	@Override
	public void onInitializeClient() {
		Settings.load();

		OPEN_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.fabricvisuals.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));
		KNIFE_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.fabricvisuals.knife_skin", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, KeyMapping.Category.MISC));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (OPEN_KEY.consumeClick()) {
				if (mc.player != null && mc.screen == null) {
					mc.setScreen(new VisualsScreen());
				}
			}
			KNIFE_KEY.setDown(Settings.knife);
			Hud.tick();
			Effects.tick(mc);
		});

		HudElementRegistry.attachElementBefore(
			VanillaHudElements.CROSSHAIR,
			Identifier.fromNamespaceAndPath(MOD_ID, "overlay"),
			Hud::render);

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (level.isClientSide() && player == Minecraft.getInstance().player) {
				Effects.onHit(entity);
			}
			return InteractionResult.PASS;
		});
	}
}
