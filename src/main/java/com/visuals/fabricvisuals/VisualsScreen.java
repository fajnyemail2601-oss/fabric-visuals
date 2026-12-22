package com.visuals.fabricvisuals;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Menu z przyciskami wlaczajacymi i wylaczajacymi poszczegolne efekty. */
public class VisualsScreen extends Screen {
	private static final int BTN_W = 150;
	private static final int STEP = 24;

	public VisualsScreen() {
		super(Component.literal("Fabric Visuals"));
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		int y0 = Math.max(40, this.height / 2 - 96);
		int lx = cx - 155;
		int rx = cx + 5;

		toggle(lx, y0, "Chińska czapka", () -> Settings.hat, v -> Settings.hat = v);
		toggle(lx, y0 + STEP, "Nóż motylkowy", () -> Settings.knife, v -> Settings.knife = v);
		toggle(lx, y0 + STEP * 2, "Jump circles", () -> Settings.jumpCircles, v -> Settings.jumpCircles = v);
		toggle(lx, y0 + STEP * 3, "Fala przy lądowaniu", () -> Settings.landing, v -> Settings.landing = v);
		toggle(lx, y0 + STEP * 4, "Efekty trafień", () -> Settings.hitEffects, v -> Settings.hitEffects = v);

		toggle(rx, y0, "Smugi cięć", () -> Settings.slash, v -> Settings.slash = v);
		toggle(rx, y0 + STEP, "Ślad za graczem", () -> Settings.trail, v -> Settings.trail = v);
		toggle(rx, y0 + STEP * 2, "Aura (orby)", () -> Settings.aura, v -> Settings.aura = v);
		toggle(rx, y0 + STEP * 3, "Licznik combo", () -> Settings.combo, v -> Settings.combo = v);
		toggle(rx, y0 + STEP * 4, "Błysk po trafieniu", () -> Settings.hitFlash, v -> Settings.hitFlash = v);

		this.addRenderableWidget(Button.builder(skyText(), b -> {
			Settings.sky = (Settings.sky + 1) % Settings.SKY_NAMES.length;
			b.setMessage(skyText());
			Settings.save();
		}).bounds(lx, y0 + STEP * 5, BTN_W, 20).build());

		this.addRenderableWidget(Button.builder(colorText(), b -> {
			Settings.color = (Settings.color + 1) % Settings.COLOR_NAMES.length;
			b.setMessage(colorText());
			Settings.save();
		}).bounds(rx, y0 + STEP * 5, BTN_W, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("Włącz wszystko"), b -> {
			Settings.setAll(true);
			Settings.save();
			this.rebuildWidgets();
		}).bounds(lx, y0 + STEP * 6, BTN_W, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("Wyłącz wszystko"), b -> {
			Settings.setAll(false);
			Settings.save();
			this.rebuildWidgets();
		}).bounds(rx, y0 + STEP * 6, BTN_W, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("Gotowe"), b -> this.onClose())
			.bounds(lx, y0 + STEP * 7, BTN_W * 2 + 10, 20).build());
	}

	private void toggle(int x, int y, String label, BooleanSupplier get, Consumer<Boolean> set) {
		this.addRenderableWidget(Button.builder(onOff(label, get.getAsBoolean()), b -> {
			set.accept(!get.getAsBoolean());
			b.setMessage(onOff(label, get.getAsBoolean()));
			Settings.save();
		}).bounds(x, y, BTN_W, 20).build());
	}

	private static Component onOff(String label, boolean on) {
		return Component.literal(label + ": ")
			.append(Component.literal(on ? "WŁ" : "WYŁ").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
	}

	private static Component skyText() {
		return Component.literal("Niebo: " + Settings.SKY_NAMES[Settings.sky]);
	}

	private static Component colorText() {
		return Component.literal("Kolor: " + Settings.COLOR_NAMES[Settings.color]);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		g.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFFFFFFF);
		g.drawCenteredString(this.font, "Klawisz K otwiera to menu (zmienisz w Sterowaniu)", this.width / 2, 26, 0xFFAAAAAA);
	}
}
