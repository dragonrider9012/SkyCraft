package dev.rimehold.world;

import dev.rimehold.Rimehold;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/**
 * The fixed map. Height depends only on x and z, never on the world seed, so every player gets the same province:
 * a frozen inland sea, a ring of settled lowland, then mountains.
 */
public final class Realm {
	public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, Rimehold.id("realm"));
	public static final int SEA = 63;

	/** y is the ground level that the terrain is flattened to inside the radius. */
	public record Site(String name, int x, int z, int y, int radius) {}

	public static final Site MINE = new Site("Deepcut Mine", 120, 470, 92, 20);
	public static final Site VILLAGE = new Site("Harrowmere", 0, 340, 74, 38);
	public static final Site CAMP = new Site("Cutpurse Hollow", -170, 390, 84, 20);
	public static final Site BARROW = new Site("Barrow of the Quiet King", 60, 245, 70, 14);
	public static final Site[] SITES = {MINE, VILLAGE, CAMP, BARROW};
	private static final Site[][] ROADS = {{MINE, VILLAGE}, {VILLAGE, CAMP}, {VILLAGE, BARROW}};
	public static final BlockPos START = new BlockPos(MINE.x, MINE.y + 1, MINE.z - 2);

	private static final double[][] PROFILE = {
		{0, 44}, {180, 48}, {225, 67}, {420, 88}, {640, 185}, {900, 205}
	};

	private Realm() {}

	public static int height(int x, int z) {
		double r = Math.sqrt((double) x * x + (double) z * z);
		double base = PROFILE[PROFILE.length - 1][1];
		for (int i = 1; i < PROFILE.length; i++) {
			if (r < PROFILE[i][0]) {
				double t = (r - PROFILE[i - 1][0]) / (PROFILE[i][0] - PROFILE[i - 1][0]);
				base = Mth.lerp(smooth(t), PROFILE[i - 1][1], PROFILE[i][1]);
				break;
			}
		}
		double rough = Mth.clampedLerp(4, 38, (r - 230) / 400);
		double n = noise(x / 95.0, z / 95.0) * 0.6 + noise(x / 38.0 + 90, z / 38.0) * 0.28 + noise(x / 14.0, z / 14.0 + 70) * 0.12;
		double h = base + (n * 2 - 1) * rough;
		for (Site s : SITES) {
			double d = Math.sqrt((double) (x - s.x) * (x - s.x) + (double) (z - s.z) * (z - s.z));
			if (d < s.radius + 26) h = Mth.lerp(smooth(Mth.clamp((d - s.radius) / 26, 0, 1)), s.y, h);
		}
		return (int) Math.floor(h);
	}

	public static boolean isRoad(int x, int z) {
		for (Site[] road : ROADS) {
			double ax = road[0].x, az = road[0].z, bx = road[1].x - ax, bz = road[1].z - az;
			double t = Mth.clamp(((x - ax) * bx + (z - az) * bz) / (bx * bx + bz * bz), 0, 1);
			double wobble = Math.sin(t * Math.PI * 4) * Math.sin(t * Math.PI) * 7;
			double len = Math.sqrt(bx * bx + bz * bz);
			double px = ax + bx * t - bz / len * wobble, pz = az + bz * t + bx / len * wobble;
			if ((x - px) * (x - px) + (z - pz) * (z - pz) < 4) return true;
		}
		return false;
	}

	/** True where trees and other random features must not grow. */
	public static boolean isBuilt(int chunkX, int chunkZ) {
		int cx = chunkX * 16 + 8, cz = chunkZ * 16 + 8;
		for (Site s : SITES) {
			if (Math.abs(cx - s.x) < s.radius + 26 && Math.abs(cz - s.z) < s.radius + 26) return true;
		}
		return Blueprint.touches(chunkX, chunkZ);
	}

	private static double smooth(double t) {
		return t * t * (3 - 2 * t);
	}

	public static int hash(int x, int y, int z) {
		int h = x * 374761393 + y * 668265263 + z * 1274126177;
		h = (h ^ (h >>> 13)) * 1274126177;
		return (h ^ (h >>> 16)) & 0x7fffffff;
	}

	private static double noise(double x, double z) {
		int xi = Mth.floor(x), zi = Mth.floor(z);
		double u = smooth(x - xi), v = smooth(z - zi);
		return Mth.lerp(v, Mth.lerp(u, corner(xi, zi), corner(xi + 1, zi)), Mth.lerp(u, corner(xi, zi + 1), corner(xi + 1, zi + 1)));
	}

	private static double corner(int x, int z) {
		return hash(x, 17, z) / (double) 0x7fffffff;
	}
}
