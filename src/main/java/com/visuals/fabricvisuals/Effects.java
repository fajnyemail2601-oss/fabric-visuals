package com.visuals.fabricvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Wszystkie efekty swiata gry. Opieraja sie na czasteczkach (particles), wiec nie ruszaja
 * silnika renderowania i sa odporne na zmiany API miedzy wersjami.
 */
public final class Effects {
	private static final class Ring {
		final double x, y, z;
		final boolean big;
		int age;

		Ring(double x, double y, double z, boolean big) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.big = big;
		}
	}

	private static final List<Ring> RINGS = new ArrayList<>();
	private static int tick;
	private static boolean wasOnGround = true;
	private static boolean wasSwinging;
	private static boolean slashFlip;
	private static double lastVy;

	private Effects() {}

	private static DustParticleOptions dust(int rgb, float scale) {
		return new DustParticleOptions(rgb, scale);
	}

	public static void tick(Minecraft mc) {
		LocalPlayer p = mc.player;
		ClientLevel level = mc.level;
		if (p == null || level == null) {
			RINGS.clear();
			return;
		}
		tick++;

		Vec3 vel = p.getDeltaMovement();
		boolean onGround = p.onGround();

		// --- Jump circles / landing shockwave ---
		if (Settings.jumpCircles && wasOnGround && !onGround && vel.y > 0.1) {
			RINGS.add(new Ring(p.getX(), p.getY() + 0.03, p.getZ(), false));
		}
		if (Settings.landing && !wasOnGround && onGround && lastVy < -0.6) {
			RINGS.add(new Ring(p.getX(), p.getY() + 0.03, p.getZ(), true));
		}
		wasOnGround = onGround;
		lastVy = vel.y;

		Iterator<Ring> it = RINGS.iterator();
		while (it.hasNext()) {
			Ring r = it.next();
			spawnRing(level, r);
			r.age++;
			if (r.age > (r.big ? 12 : 9)) {
				it.remove();
			}
		}

		// --- Czapka (tylko w widoku z trzeciej osoby) ---
		if (Settings.hat && !mc.options.getCameraType().isFirstPerson()) {
			spawnHat(level, p);
		}

		// --- Aura i slad ---
		if (Settings.aura) {
			spawnAura(level, p);
		}
		if (Settings.trail && vel.horizontalDistance() > 0.06) {
			spawnTrail(level, p);
		}

		// --- Cios (smuga) ---
		boolean swinging = p.swinging;
		if (Settings.slash && swinging && !wasSwinging) {
			spawnSlash(level, p);
		}
		wasSwinging = swinging;

		// --- Niebo ---
		if (Settings.sky != 0) {
			spawnSky(level, p);
		}
	}

	/** Wywolywane po kliknieciu w encje (atak). */
	public static void onHit(Entity e) {
		Hud.onHit();
		if (!Settings.hitEffects) {
			return;
		}
		Level level = e.level();
		RandomSource rnd = e.getRandom();
		double x = e.getX();
		double y = e.getY() + e.getBbHeight() * 0.5;
		double z = e.getZ();

		for (int i = 0; i < 24; i++) {
			level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z,
				(rnd.nextDouble() - 0.5) * 0.9, (rnd.nextDouble() - 0.2) * 0.7, (rnd.nextDouble() - 0.5) * 0.9);
		}
		for (int i = 0; i < 14; i++) {
			level.addParticle(ParticleTypes.CRIT, x, y, z,
				(rnd.nextDouble() - 0.5) * 1.2, rnd.nextDouble() * 0.8, (rnd.nextDouble() - 0.5) * 1.2);
		}
		for (int i = 0; i < 18; i++) {
			level.addParticle(dust(Settings.accent(tick + i * 7), 1.0f), x, y, z,
				(rnd.nextDouble() - 0.5) * 0.6, (rnd.nextDouble() - 0.5) * 0.6, (rnd.nextDouble() - 0.5) * 0.6);
		}
		RINGS.add(new Ring(x, e.getY() + 0.05, z, true));
	}

	private static void spawnRing(ClientLevel level, Ring r) {
		double radius = (r.big ? 0.5 : 0.35) + r.age * (r.big ? 0.4 : 0.3);
		int n = Math.min(64, 12 + (int) (radius * 10));
		int main = Settings.accent(tick + r.age * 6);

		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n;
			level.addParticle(dust(main, 1.0f),
				r.x + Math.cos(a) * radius, r.y, r.z + Math.sin(a) * radius, 0, 0, 0);
		}
		double inner = radius * 0.6;
		int m = n / 2;
		for (int i = 0; i < m; i++) {
			double a = Math.PI * 2 * i / m + 0.3;
			level.addParticle(dust(0xFFFFFF, 0.7f),
				r.x + Math.cos(a) * inner, r.y + 0.02, r.z + Math.sin(a) * inner, 0, 0, 0);
		}
		if (r.age % 2 == 0) {
			double a = level.getRandom().nextDouble() * Math.PI * 2;
			level.addParticle(ParticleTypes.END_ROD,
				r.x + Math.cos(a) * radius, r.y + 0.05, r.z + Math.sin(a) * radius, 0, 0.03, 0);
		}
	}

	/** Chinska czapka (douli): szeroki, plaski stozek ze zlota obwodka. */
	private static void spawnHat(ClientLevel level, LocalPlayer p) {
		RandomSource rnd = p.getRandom();
		double cx = p.getX();
		double cz = p.getZ();
		double top = p.getY() + p.getBbHeight() + 0.02;

		for (int i = 0; i < 12; i++) {
			double k = rnd.nextDouble();
			double r = 0.78 * (1 - k) + 0.03;
			double a = rnd.nextDouble() * Math.PI * 2;
			int col = (rnd.nextInt(4) == 0) ? 0xFF4A3A : 0xC81E1E;
			level.addParticle(dust(col, 0.5f),
				cx + Math.cos(a) * r, top + 0.04 + 0.38 * k, cz + Math.sin(a) * r, 0, 0, 0);
		}
		for (int i = 0; i < 6; i++) {
			double a = rnd.nextDouble() * Math.PI * 2;
			level.addParticle(dust(0xFFC83C, 0.5f),
				cx + Math.cos(a) * 0.8, top + 0.03, cz + Math.sin(a) * 0.8, 0, 0, 0);
		}
		if (tick % 3 == 0) {
			level.addParticle(ParticleTypes.END_ROD, cx, top + 0.45, cz,
				(rnd.nextDouble() - 0.5) * 0.02, 0.02, (rnd.nextDouble() - 0.5) * 0.02);
		}
		if (tick % 5 == 0) {
			double a = rnd.nextDouble() * Math.PI * 2;
			level.addParticle(ParticleTypes.END_ROD,
				cx + Math.cos(a) * 0.8, top + 0.05, cz + Math.sin(a) * 0.8, 0, 0.01, 0);
		}
	}

	private static void spawnAura(ClientLevel level, LocalPlayer p) {
		for (int i = 0; i < 3; i++) {
			double a = tick * 0.18 + i * (Math.PI * 2 / 3);
			double y = p.getY() + 0.9 + Math.sin(tick * 0.08 + i * 2) * 0.45;
			double x = p.getX() + Math.cos(a) * 0.95;
			double z = p.getZ() + Math.sin(a) * 0.95;
			level.addParticle(ParticleTypes.END_ROD, x, y, z, 0, 0, 0);
			level.addParticle(dust(Settings.accent(tick + i * 40), 0.8f), x, y, z, 0, 0, 0);
		}
	}

	private static void spawnTrail(ClientLevel level, LocalPlayer p) {
		RandomSource rnd = p.getRandom();
		for (int i = 0; i < 2; i++) {
			level.addParticle(dust(Settings.accent(tick + i * 15), 0.9f),
				p.getX() + (rnd.nextDouble() - 0.5) * 0.4, p.getY() + 0.1 + rnd.nextDouble() * 0.2,
				p.getZ() + (rnd.nextDouble() - 0.5) * 0.4, 0, 0, 0);
		}
		if (tick % 2 == 0) {
			level.addParticle(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.15, p.getZ(), 0, 0.02, 0);
		}
	}

	/** Przekatna smuga noza przed graczem, naprzemiennie lewo/prawo. */
	private static void spawnSlash(ClientLevel level, LocalPlayer p) {
		Vec3 f = p.getLookAngle();
		Vec3 right = f.cross(new Vec3(0, 1, 0));
		if (right.lengthSqr() < 1.0E-4) {
			right = new Vec3(1, 0, 0);
		}
		right = right.normalize();
		Vec3 up = right.cross(f).normalize();
		Vec3 origin = p.getEyePosition().add(0, -0.25, 0);
		double flip = slashFlip ? -1 : 1;
		slashFlip = !slashFlip;

		int steps = 22;
		for (int i = 0; i <= steps; i++) {
			double u = i / (double) steps * 2 - 1; // -1..1
			double a = u * 1.2;
			Vec3 pt = origin
				.add(f.scale(Math.cos(a) * 1.9))
				.add(right.scale(Math.sin(a) * 1.9 * flip))
				.add(up.scale(u * 0.7));
			level.addParticle(dust(Settings.accent(tick + i * 5), 1.1f), pt.x, pt.y, pt.z, 0, 0, 0);
			level.addParticle(dust(0xFFFFFF, 0.6f), pt.x, pt.y, pt.z, 0, 0, 0);
			if (i % 4 == 0) {
				level.addParticle(ParticleTypes.END_ROD, pt.x, pt.y, pt.z, 0, 0, 0);
			}
		}
	}

	/**
	 * Czasteczki "nieba". Czasteczki dalej niz ok. 32 bloki od kamery nie sa tworzone,
	 * dlatego wszystko jest blisko gracza.
	 */
	private static void spawnSky(ClientLevel level, LocalPlayer p) {
		RandomSource r = p.getRandom();
		double px = p.getX();
		double py = p.getY();
		double pz = p.getZ();

		switch (Settings.sky) {
			case 1 -> { // zachod slonca: cieple pylki swiatla
				for (int i = 0; i < 3; i++) {
					int col = r.nextBoolean() ? 0xFFA040 : 0xFF6090;
					level.addParticle(dust(col, 1.0f),
						px + (r.nextDouble() - 0.5) * 32, py + 2 + r.nextDouble() * 9,
						pz + (r.nextDouble() - 0.5) * 32, 0, 0, 0);
				}
			}
			case 2 -> { // neonowa noc: neonowy "deszcz"
				for (int i = 0; i < 6; i++) {
					int col = r.nextBoolean() ? 0xFF00E6 : 0x00E5FF;
					double x = px + (r.nextDouble() - 0.5) * 28;
					double z = pz + (r.nextDouble() - 0.5) * 28;
					level.addParticle(dust(col, 1.2f), x, py + 10 + r.nextDouble() * 6, z, 0, 0, 0);
				}
				if (tick % 2 == 0) {
					level.addParticle(ParticleTypes.END_ROD,
						px + (r.nextDouble() - 0.5) * 24, py + 14, pz + (r.nextDouble() - 0.5) * 24, 0, -0.05, 0);
				}
			}
			case 3 -> { // zorza polarna: faliste wstegi na polnoc i poludnie
				for (int i = 0; i < 14; i++) {
					double dx = (r.nextDouble() - 0.5) * 44;
					double side = (i % 2 == 0) ? 1 : -1;
					double wave = Math.sin((px + dx) * 0.08 + tick * 0.02) * 4;
					double z = pz + side * (20 + wave);
					double y = py + 15 + r.nextDouble() * 10 + Math.sin((px + dx) * 0.15 + tick * 0.03) * 2;
					int col = r.nextInt(3) == 0 ? 0x9B5CFF : (r.nextBoolean() ? 0x39FFB0 : 0x2BFF6A);
					level.addParticle(dust(col, 3.0f), px + dx, y, z, 0, 0, 0);
				}
			}
			case 4 -> { // krwawy ksiezyc: czerwony popiol
				for (int i = 0; i < 4; i++) {
					level.addParticle(dust(r.nextBoolean() ? 0xFF2020 : 0x7A0000, 0.9f),
						px + (r.nextDouble() - 0.5) * 30, py + 6 + r.nextDouble() * 8,
						pz + (r.nextDouble() - 0.5) * 30, 0, 0, 0);
				}
			}
			case 5 -> { // galaktyka: gwiazdy + spadajace gwiazdy
				for (int i = 0; i < 8; i++) {
					int[] cols = {0xFFFFFF, 0xAFC8FF, 0xFFE9A0};
					double ang = r.nextDouble() * Math.PI * 2;
					double rad = r.nextDouble() * 20;
					level.addParticle(dust(cols[r.nextInt(3)], 0.9f),
						px + Math.cos(ang) * rad, py + 10 + r.nextDouble() * 14,
						pz + Math.sin(ang) * rad, 0, 0, 0);
				}
				if (tick % 40 == 0) {
					level.addParticle(ParticleTypes.END_ROD,
						px - 12, py + 22, pz - 8, 0.6, -0.3, 0.4);
				}
			}
			default -> {
			}
		}
	}
}
