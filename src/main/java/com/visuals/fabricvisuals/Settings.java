package com.visuals.fabricvisuals;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Wszystkie przelaczniki moda + zapis do pliku config/fabricvisuals.properties. */
public final class Settings {
	public static boolean hat = true;
	public static boolean knife = true;
	public static boolean jumpCircles = true;
	public static boolean landing = true;
	public static boolean hitEffects = true;
	public static boolean slash = true;
	public static boolean trail = true;
	public static boolean aura = false;
	public static boolean combo = true;
	public static boolean hitFlash = true;

	/** 0 = brak, 1..5 = presety nieba. */
	public static int sky = 0;
	/** Indeks koloru akcentu; ostatni = teczowy. */
	public static int color = 0;

	public static final String[] SKY_NAMES = {
		"Wyłączone", "Zachód słońca", "Neonowa noc", "Zorza polarna", "Krwawy księżyc", "Galaktyka"
	};
	public static final String[] COLOR_NAMES = {
		"Cyjan", "Magenta", "Złoty", "Zielony", "Czerwony", "Fiolet", "Tęcza"
	};
	public static final int[] COLORS = {
		0x00FFFF, 0xFF00FF, 0xFFD700, 0x39FF14, 0xFF2020, 0x9B5CFF
	};

	private Settings() {}

	/** Aktualny kolor akcentu (RGB). Dla trybu teczowego zalezy od {@code t}. */
	public static int accent(int t) {
		if (color >= COLORS.length) {
			return Mth.hsvToRgb((t % 120) / 120f, 0.9f, 1f);
		}
		return COLORS[color];
	}

	public static void setAll(boolean on) {
		hat = on;
		knife = on;
		jumpCircles = on;
		landing = on;
		hitEffects = on;
		slash = on;
		trail = on;
		aura = on;
		combo = on;
		hitFlash = on;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("fabricvisuals.properties");
	}

	public static void load() {
		Path f = file();
		if (!Files.exists(f)) {
			return;
		}
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
			p.load(r);
		} catch (IOException e) {
			return;
		}
		hat = bool(p, "hat", hat);
		knife = bool(p, "knife", knife);
		jumpCircles = bool(p, "jumpCircles", jumpCircles);
		landing = bool(p, "landing", landing);
		hitEffects = bool(p, "hitEffects", hitEffects);
		slash = bool(p, "slash", slash);
		trail = bool(p, "trail", trail);
		aura = bool(p, "aura", aura);
		combo = bool(p, "combo", combo);
		hitFlash = bool(p, "hitFlash", hitFlash);
		sky = clamp(integer(p, "sky", sky), 0, SKY_NAMES.length - 1);
		color = clamp(integer(p, "color", color), 0, COLOR_NAMES.length - 1);
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("hat", String.valueOf(hat));
		p.setProperty("knife", String.valueOf(knife));
		p.setProperty("jumpCircles", String.valueOf(jumpCircles));
		p.setProperty("landing", String.valueOf(landing));
		p.setProperty("hitEffects", String.valueOf(hitEffects));
		p.setProperty("slash", String.valueOf(slash));
		p.setProperty("trail", String.valueOf(trail));
		p.setProperty("aura", String.valueOf(aura));
		p.setProperty("combo", String.valueOf(combo));
		p.setProperty("hitFlash", String.valueOf(hitFlash));
		p.setProperty("sky", String.valueOf(sky));
		p.setProperty("color", String.valueOf(color));
		try (Writer w = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
			p.store(w, "Fabric Visuals");
		} catch (IOException ignored) {
			// nie krytyczne
		}
	}

	private static boolean bool(Properties p, String key, boolean def) {
		String v = p.getProperty(key);
		return v == null ? def : Boolean.parseBoolean(v);
	}

	private static int integer(Properties p, String key, int def) {
		try {
			return Integer.parseInt(p.getProperty(key, String.valueOf(def)));
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static int clamp(int v, int lo, int hi) {
		return Math.max(lo, Math.min(hi, v));
	}
}
