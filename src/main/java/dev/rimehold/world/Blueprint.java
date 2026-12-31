package dev.rimehold.world;

import dev.rimehold.ModItems;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Every hand-placed building on the map, computed once and handed out chunk by chunk. */
public final class Blueprint {
	private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();

	private final Map<Long, Map<BlockPos, BlockState>> blocks = new HashMap<>();
	private final Map<BlockPos, String> loot = new HashMap<>();

	private static final class Holder {
		static final Blueprint INSTANCE = new Blueprint();
	}

	private Blueprint() {
		mine();
		village();
		camp();
		barrow();
	}

	public static Map<BlockPos, BlockState> in(ChunkPos chunk) {
		return Holder.INSTANCE.blocks.getOrDefault(chunk.toLong(), Map.of());
	}

	public static boolean touches(int chunkX, int chunkZ) {
		return Holder.INSTANCE.blocks.containsKey(ChunkPos.asLong(chunkX, chunkZ));
	}

	public static String lootAt(BlockPos pos) {
		return Holder.INSTANCE.loot.get(pos);
	}

	private void set(int x, int y, int z, BlockState state) {
		blocks.computeIfAbsent(ChunkPos.asLong(x >> 4, z >> 4), k -> new LinkedHashMap<>()).put(new BlockPos(x, y, z), state);
	}

	private void set(int x, int y, int z, Block block) {
		set(x, y, z, block.defaultBlockState());
	}

	private void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
		for (int x = x1; x <= x2; x++) for (int y = y1; y <= y2; y++) for (int z = z1; z <= z2; z++) set(x, y, z, state);
	}

	private void chest(int x, int y, int z, Direction facing, String table) {
		set(x, y, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
		loot.put(new BlockPos(x, y, z), "rimehold:chests/" + table);
	}

	private void torch(int x, int y, int z, Direction facing) {
		set(x, y, z, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, facing));
	}

	private void mine() {
		int x = Realm.MINE.x(), y = Realm.MINE.y(), z = Realm.MINE.z();
		int start = z + 16, end = z + 62;
		for (int t = start; t <= end; t++) {
			for (int dx = -3; dx <= 3; dx++) for (int dy = 0; dy <= 5; dy++) {
				boolean shell = Math.abs(dx) == 3 || dy == 0 || dy == 5;
				if (!shell) set(x + dx, y + dy, t, AIR);
				else if (t > start + 6) {
					int h = Realm.hash(x + dx, y + dy, t) % 14;
					set(x + dx, y + dy, t, h == 0 ? ModItems.RIMESTEEL_ORE : h == 1 ? Blocks.IRON_ORE : h == 2 ? Blocks.COAL_ORE : h < 6 ? Blocks.COBBLESTONE : Blocks.STONE);
				}
			}
			if ((t - start) % 6 == 0) {
				fill(x - 2, y + 1, t, x - 2, y + 3, t, Blocks.SPRUCE_LOG.defaultBlockState());
				fill(x + 2, y + 1, t, x + 2, y + 3, t, Blocks.SPRUCE_LOG.defaultBlockState());
				fill(x - 2, y + 4, t, x + 2, y + 4, t, Blocks.SPRUCE_PLANKS.defaultBlockState());
				torch(x - 1, y + 3, t, Direction.EAST);
			} else {
				set(x, y + 1, t, Blocks.RAIL);
			}
		}
		// The cave-in that closed the deep levels.
		for (int t = end - 7; t <= end; t++) for (int dx = -2; dx <= 2; dx++) for (int dy = 1; dy <= 4; dy++) {
			if (dy <= t - (end - 7) + Realm.hash(x + dx, 3, t) % 2) set(x + dx, y + dy, t, dy % 2 == 0 ? Blocks.COBBLESTONE : Blocks.GRAVEL);
		}
		chest(x + 1, y + 1, end - 9, Direction.WEST, "mine");
		// Warden's shelter.
		fill(x - 12, y + 1, z - 6, x - 7, y + 4, z - 6, Blocks.SPRUCE_PLANKS.defaultBlockState());
		fill(x - 12, y + 4, z - 6, x - 7, y + 4, z - 2, Blocks.SPRUCE_SLAB.defaultBlockState());
		for (int px : new int[] {x - 12, x - 7}) fill(px, y + 1, z - 2, px, y + 3, z - 2, Blocks.SPRUCE_FENCE.defaultBlockState());
		set(x - 11, y + 1, z - 5, Blocks.BARREL);
		set(x - 10, y + 1, z - 5, Blocks.CRAFTING_TABLE);
		set(x - 5, y + 1, z - 3, Blocks.CAMPFIRE);
	}

	private void village() {
		int x = Realm.VILLAGE.x(), y = Realm.VILLAGE.y(), z = Realm.VILLAGE.z();
		for (int dx = -9; dx <= 9; dx++) for (int dz = -9; dz <= 9; dz++) {
			if (dx * dx + dz * dz <= 81) set(x + dx, y, z + dz, Realm.hash(x + dx, 1, z + dz) % 3 == 0 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS);
		}
		// Well.
		fill(x - 2, y + 1, z - 2, x + 2, y + 1, z + 2, Blocks.COBBLESTONE_WALL.defaultBlockState());
		fill(x - 1, y - 2, z - 1, x + 1, y + 1, z + 1, Blocks.WATER.defaultBlockState());
		for (int sx = -2; sx <= 2; sx += 4) for (int sz = -2; sz <= 2; sz += 4) fill(x + sx, y + 2, z + sz, x + sx, y + 3, z + sz, Blocks.SPRUCE_FENCE.defaultBlockState());
		fill(x - 2, y + 4, z - 2, x + 2, y + 4, z + 2, Blocks.SPRUCE_SLAB.defaultBlockState());

		house(x - 8, z - 27, 17, 11, true);    // The Low Lantern, inn
		house(x - 6, z + 16, 13, 9, false);    // Reeve's hall
		house(x + 16, z - 8, 9, 9, true);
		house(x + 16, z + 8, 9, 8, false);
		house(x - 25, z - 8, 9, 9, true);
		house(x - 25, z + 8, 9, 8, false);
		// Inn beds.
		for (int i = 0; i < 3; i++) bed(x - 6 + i * 3, y + 1, z - 25);
		chest(x + 6, y + 1, z - 25, Direction.SOUTH, "village");
		// Open forge.
		fill(x + 26, y, z - 3, x + 32, y, z + 3, Blocks.COBBLESTONE.defaultBlockState());
		for (int px : new int[] {x + 26, x + 32}) for (int pz : new int[] {z - 3, z + 3}) fill(px, y + 1, pz, px, y + 3, pz, Blocks.SPRUCE_LOG.defaultBlockState());
		fill(x + 26, y + 4, z - 3, x + 32, y + 4, z + 3, Blocks.SPRUCE_SLAB.defaultBlockState());
		set(x + 31, y + 1, z - 2, Blocks.BLAST_FURNACE);
		set(x + 31, y + 1, z, Blocks.ANVIL);
		set(x + 31, y + 1, z + 2, Blocks.SMITHING_TABLE);
		set(x + 27, y + 1, z - 2, Blocks.CRAFTING_TABLE);
		for (int a = 0; a < 8; a++) {
			int lx = x + (int) Math.round(Math.cos(a * Math.PI / 4 + 0.4) * 12), lz = z + (int) Math.round(Math.sin(a * Math.PI / 4 + 0.4) * 12);
			set(lx, y + 1, lz, Blocks.SPRUCE_FENCE);
			set(lx, y + 2, lz, Blocks.SPRUCE_FENCE);
			set(lx, y + 3, lz, Blocks.LANTERN);
		}
	}

	private void bed(int x, int y, int z) {
		BlockState bed = Blocks.BLUE_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
		set(x, y, z, bed.setValue(BedBlock.PART, BedPart.HEAD));
		set(x, y, z + 1, bed.setValue(BedBlock.PART, BedPart.FOOT));
	}

	/** A timber house with a stepped gable roof. The door is on the side that faces the square. */
	private void house(int x, int z, int w, int d, boolean stoneBase) {
		int y = Realm.VILLAGE.y();
		int x2 = x + w - 1, z2 = z + d - 1;
		BlockState wall = Blocks.SPRUCE_PLANKS.defaultBlockState();
		fill(x, y, z, x2, y, z2, Blocks.OAK_PLANKS.defaultBlockState());
		for (int i = x; i <= x2; i++) for (int k = z; k <= z2; k++) for (int h = 1; h <= 4; h++) {
			boolean edgeX = i == x || i == x2, edgeZ = k == z || k == z2;
			if (edgeX && edgeZ) set(i, y + h, k, Blocks.SPRUCE_LOG);
			else if (edgeX || edgeZ) {
				boolean window = h == 2 && (edgeX ? (k - z) % 3 == 1 : (i - x) % 4 == 2);
				set(i, y + h, k, window ? Blocks.GLASS.defaultBlockState() : h == 1 && stoneBase ? Blocks.COBBLESTONE.defaultBlockState() : wall);
			} else set(i, y + h, k, AIR);
		}
		for (int s = 0; z - 1 + s <= z2 + 1 - s; s++) {
			int a = z - 1 + s, b = z2 + 1 - s, ry = y + 5 + s;
			for (int i = x - 1; i <= x2 + 1; i++) {
				if (a == b) {
					set(i, ry, a, Blocks.DARK_OAK_SLAB);
				} else {
					set(i, ry, a, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
					set(i, ry, b, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
				}
			}
			for (int k = a + 1; k < b; k++) {
				set(x, ry, k, wall);
				set(x2, ry, k, wall);
				for (int i = x + 1; i < x2; i++) set(i, ry, k, AIR);
			}
		}
		int cx = Realm.VILLAGE.x(), cz = Realm.VILLAGE.z();
		int midX = (x + x2) / 2, midZ = (z + z2) / 2;
		if (Math.abs(midX - cx) > Math.abs(midZ - cz)) door(midX < cx ? x2 : x, y + 1, midZ, midX < cx ? Direction.WEST : Direction.EAST);
		else door(midX, y + 1, midZ < cz ? z2 : z, midZ < cz ? Direction.NORTH : Direction.SOUTH);
		fill(x + 1, y + 5, midZ, x2 - 1, y + 5, midZ, Blocks.SPRUCE_LOG.defaultBlockState()
			.setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.X));
		set(midX, y + 4, midZ, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
	}

	private void door(int x, int y, int z, Direction inward) {
		BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, inward);
		set(x, y, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
		set(x, y + 1, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
	}

	private void camp() {
		int x = Realm.CAMP.x(), y = Realm.CAMP.y(), z = Realm.CAMP.z();
		for (int dx = -17; dx <= 17; dx++) for (int dz = -17; dz <= 17; dz++) {
			double d = Math.sqrt(dx * dx + dz * dz);
			// The gap faces east, toward the trail from Harrowmere.
			if (d >= 15.5 && d < 16.6 && !(dx > 0 && Math.abs(dz + 5) < 5)) {
				fill(x + dx, y + 1, z + dz, x + dx, y + 3 + Realm.hash(dx, 5, dz) % 2, z + dz, Blocks.SPRUCE_LOG.defaultBlockState());
			}
		}
		tent(x - 9, z - 7, Blocks.RED_WOOL);
		tent(x - 9, z + 4, Blocks.BROWN_WOOL);
		tent(x + 3, z + 7, Blocks.BROWN_WOOL);
		set(x, y + 1, z, Blocks.CAMPFIRE);
		set(x + 2, y + 1, z + 1, Blocks.SPRUCE_LOG);
		set(x - 2, y + 1, z - 1, Blocks.SPRUCE_LOG);
		set(x - 12, y + 1, z, Blocks.BARREL);
		chest(x - 11, y + 1, z - 5, Direction.EAST, "bandit");
	}

	private void tent(int x, int z, Block cloth) {
		int y = Realm.CAMP.y();
		for (int k = z; k < z + 5; k++) {
			for (int h = 0; h < 3; h++) {
				set(x - 2 + h, y + 1 + h, k, cloth);
				set(x + 2 - h, y + 1 + h, k, cloth);
			}
		}
	}

	private void room(int x1, int y1, int z1, int x2, int y2, int z2) {
		for (int x = x1; x <= x2; x++) for (int y = y1; y <= y2; y++) for (int z = z1; z <= z2; z++) {
			boolean shell = x == x1 || x == x2 || y == y1 || y == y2 || z == z1 || z == z2;
			set(x, y, z, shell ? stone(x, y, z) : AIR);
		}
	}

	private static BlockState stone(int x, int y, int z) {
		int h = Realm.hash(x, y, z) % 8;
		return (h == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS : h == 1 ? Blocks.COBBLED_DEEPSLATE : h == 2 ? Blocks.PACKED_ICE : Blocks.DEEPSLATE_BRICKS).defaultBlockState();
	}

	private void barrow() {
		int x = Realm.BARROW.x(), y = Realm.BARROW.y(), z = Realm.BARROW.z();
		// Standing stones and doorway.
		for (int a = 0; a < 10; a++) {
			int sx = x + (int) Math.round(Math.cos(a * Math.PI / 5) * 11), sz = z + (int) Math.round(Math.sin(a * Math.PI / 5) * 11);
			if (sz > z + 4 && Math.abs(sx - x) < 5) continue;
			fill(sx, y + 1, sz, sx, y + 3 + a % 3, sz, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
		}
		room(x - 3, y, z - 1, x + 3, y + 6, z + 8);
		fill(x - 1, y + 1, z - 1, x + 1, y + 3, z - 1, AIR);
		// Stairs down to the hall, twenty blocks below the surface.
		for (int i = 0; i < 20; i++) {
			int fy = y - i, fz = z + 1 + i;
			for (int dx = -2; dx <= 2; dx++) for (int dy = 0; dy <= 5; dy++) {
				if (Math.abs(dx) == 2 || dy == 5) {
					if (i > 5) set(x + dx, fy + dy, fz, stone(x + dx, fy + dy, fz));
				} else if (dy > 0) set(x + dx, fy + dy, fz, AIR);
				else {
					set(x + dx, fy, fz, Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
					set(x + dx, fy - 1, fz, Blocks.DEEPSLATE_BRICKS);
				}
			}
			if (i % 6 == 4) set(x + 1, fy + 3, fz, Blocks.SOUL_WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.WEST));
		}
		int f = y - 20, hz = z + 21;
		// Hall of niches.
		room(x - 6, f, hz, x + 6, f + 7, hz + 24);
		fill(x - 1, f + 1, hz, x + 1, f + 4, hz, AIR);
		for (int k = hz + 3; k < hz + 23; k += 5) for (int side = -1; side <= 1; side += 2) {
			fill(x + side * 4, f + 1, k, x + side * 4, f + 6, k, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
			set(x + side * 5, f + 1, k + 2, Blocks.BONE_BLOCK);
			set(x + side * 5, f + 2, k + 2, Blocks.SOUL_LANTERN);
		}
		chest(x + 5, f + 1, hz + 1, Direction.WEST, "barrow");
		// Throne room.
		int tz = hz + 24;
		room(x - 11, f, tz, x + 11, f + 11, tz + 26);
		fill(x - 1, f + 1, tz, x + 1, f + 4, tz, AIR);
		fill(x - 4, f + 1, tz + 20, x + 4, f + 1, tz + 25, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
		fill(x - 1, f + 2, tz + 24, x + 1, f + 5, tz + 24, Blocks.BLUE_ICE.defaultBlockState());
		set(x, f + 2, tz + 23, Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
		for (int side = -1; side <= 1; side += 2) for (int k = tz + 5; k <= tz + 20; k += 5) {
			fill(x + side * 7, f + 1, k, x + side * 7, f + 10, k, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
			set(x + side * 6, f + 1, k, Blocks.SOUL_CAMPFIRE);
		}
		chest(x - 3, f + 2, tz + 24, Direction.NORTH, "king");
		chest(x + 3, f + 2, tz + 24, Direction.NORTH, "barrow");
	}
}
