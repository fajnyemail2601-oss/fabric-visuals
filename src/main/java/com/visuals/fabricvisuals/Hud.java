package com.visuals.fabricvisuals;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/** Nakladki 2D: kolor nieba, slonce/ksiezyc zakotwiczone w kierunku patrzenia, combo i blysk trafienia. */
public final class Hud {
	private static int hitFlash;
	private static int combo;
	private static int comboTimer;

	private Hud() {}

	public static void onHit() {
		hitFlash = 6;
		combo++;
		comboTimer = 70;
	}

	public static void tick() {
		if (hitFlash > 0) {
			hitFlash--;
		}
		if (comboTimer > 0) {
			comboTimer--;
			if (comboTimer == 0) {
				combo = 0;
			}
		}
	}

	public static void render(GuiGraphics g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		if (p == null || mc.options.hideGui) {
			return;
		}
		int w = g.guiWidth();
		int h = g.guiHeight();

		switch (Settings.sky) {
			case 1 -> { // zachod slonca
				g.fillGradient(0, 0, w, h * 3 / 5, 0x70FF5A2A, 0x00FF5A2A);
				g.fillGradient(0, h * 2 / 5, w, h, 0x00FF8A3C, 0x40FF2E7A);
				body(g, p, w, h, 90f, -6f, 26, 0xFFFFC266, 0x30FF8A3C);
			}
			case 2 -> { // neonowa noc
				g.fillGradient(0, 0, w, h * 3 / 5, 0x7A2A0070, 0x001040C0);
				g.fillGradient(0, h * 3 / 5, w, h, 0x00FF00C8, 0x38FF00C8);
				body(g, p, w, h, -60f, -30f, 20, 0xFF7DF9FF, 0x2800FFFF);
			}
			case 3 -> { // zorza polarna
				g.fillGradient(0, 0, w, h / 2, 0x6000241C, 0x00002820);
				g.fillGradient(0, 0, w, h / 3, 0x409B5CFF, 0x0039FFB0);
			}
			case 4 -> { // krwawy ksiezyc
				g.fillGradient(0, 0, w, h * 3 / 5, 0x78400000, 0x00800000);
				g.fillGradient(0, h * 3 / 5, w, h, 0x00600000, 0x30300000);
				body(g, p, w, h, 0f, -28f, 30, 0xFFB01818, 0x30FF2020);
			}
			case 5 -> { // galaktyka
				g.fillGradient(0, 0, w, h * 3 / 5, 0x88050A30, 0x00101060);
				g.fillGradient(0, h * 3 / 5, w, h, 0x00301060, 0x30301060);
			}
			default -> {
			}
		}

		if (Settings.hitFlash && hitFlash > 0) {
			g.fill(0, 0, w, h, ((hitFlash * 9) << 24) | 0xFF2030);
		}

		if (Settings.combo && combo > 1) {
			int color = combo >= 10 ? 0xFFFF4040 : combo >= 5 ? 0xFFFFA030 : 0xFFFFD34D;
			g.drawCenteredString(mc.font, "COMBO x" + combo, w / 2, h / 2 + 24, color);
		}
	}

	/** Rysuje tarcze zakotwiczona w swiecie: yaw/pitch to kierunek, w ktorym "wisi". */
	private static void body(GuiGraphics g, LocalPlayer p, int w, int h, float yaw, float pitch,
							 int radius, int color, int glow) {
		float dy = Mth.wrapDegrees(yaw - p.getYRot());
		float dp = pitch - p.getXRot();
		int cx = w / 2 + (int) (dy * w / 80f);
		int cy = h / 2 + (int) (dp * h / 55f);
		if (cx < -radius * 2 || cx > w + radius * 2 || cy < -radius * 2 || cy > h + radius * 2) {
			return;
		}
		disc(g, cx, cy, (int) (radius * 1.7f), glow);
		disc(g, cx, cy, radius, color);
	}

	private static void disc(GuiGraphics g, int cx, int cy, int r, int color) {
		for (int dy = -r; dy <= r; dy++) {
			int hw = (int) Math.sqrt((double) r * r - (double) dy * dy);
			g.fill(cx - hw, cy + dy, cx + hw, cy + dy + 1, color);
		}
	}
}
