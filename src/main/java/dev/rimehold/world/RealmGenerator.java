package dev.rimehold.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.rimehold.ModItems;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.StructureSet;

public class RealmGenerator extends ChunkGenerator {
	public static final MapCodec<RealmGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
	).apply(i, RealmGenerator::new));

	private static final int MIN_Y = -64, DEPTH = 384;

	public RealmGenerator(BiomeSource biomes) {
		super(biomes);
	}

	@Override
	protected MapCodec<? extends ChunkGenerator> codec() {
		return CODEC;
	}

	private static BlockState ground(int x, int y, int z, int h, boolean road) {
		if (y == MIN_Y) return Blocks.BEDROCK.defaultBlockState();
		if (y > h) {
			if (y < Realm.SEA) return Blocks.WATER.defaultBlockState();
			return y == Realm.SEA ? Blocks.ICE.defaultBlockState() : Blocks.AIR.defaultBlockState();
		}
		if (h < Realm.SEA + 2 && y > h - 4) return Blocks.GRAVEL.defaultBlockState();
		if (h > 150 && y > h - 4) return h > 165 ? Blocks.SNOW_BLOCK.defaultBlockState() : Blocks.STONE.defaultBlockState();
		if (y == h) return road ? Blocks.DIRT_PATH.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
		if (y > h - 4) return Blocks.DIRT.defaultBlockState();
		if (y > 10 && Realm.hash(x, y, z) % 700 == 0) return ModItems.RIMESTEEL_ORE.defaultBlockState();
		return (y < 0 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState();
	}

	@Override
	public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState random, StructureManager structures, ChunkAccess chunk) {
		Heightmap floor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
		Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean built = Realm.isBuilt(chunk.getPos().x, chunk.getPos().z);
		for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
			int x = chunk.getPos().getBlockX(dx), z = chunk.getPos().getBlockZ(dz);
			int h = Realm.height(x, z);
			boolean road = h >= Realm.SEA + 2 && Realm.isRoad(x, z);
			for (int y = MIN_Y; y <= Math.max(h, Realm.SEA); y++) {
				BlockState state = ground(x, y, z, h, road);
				if (built && y == h && state.is(Blocks.GRASS_BLOCK)) state = state.setValue(GrassBlock.SNOWY, true);
				chunk.setBlockState(pos.set(x, y, z), state, false);
				floor.update(dx, y, dz, state);
				surface.update(dx, y, dz, state);
			}
			// Built areas skip random features, so they need their snow cover here.
			if (built && h >= Realm.SEA + 2 && !road) chunk.setBlockState(pos.set(x, h + 1, z), Blocks.SNOW.defaultBlockState(), false);
		}
		Blueprint.in(chunk.getPos()).forEach((at, state) -> {
			chunk.setBlockState(at, state, false);
			floor.update(at.getX() & 15, at.getY(), at.getZ() & 15, state);
			surface.update(at.getX() & 15, at.getY(), at.getZ() & 15, state);
			// Snow cannot rest on floors, paths or steps that replaced the ground.
			BlockPos up = at.above();
			if (chunk.getBlockState(up).is(Blocks.SNOW)) chunk.setBlockState(up, Blocks.AIR.defaultBlockState(), false);
			String table = Blueprint.lootAt(at);
			if (table != null) {
				CompoundTag tag = new CompoundTag();
				tag.putString("id", "minecraft:chest");
				tag.putInt("x", at.getX());
				tag.putInt("y", at.getY());
				tag.putInt("z", at.getZ());
				tag.putString("LootTable", table);
				chunk.setBlockEntityNbt(tag);
			}
		});
		return CompletableFuture.completedFuture(chunk);
	}

	@Override
	public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
		if (!Realm.isBuilt(chunk.getPos().x, chunk.getPos().z)) super.applyBiomeDecoration(level, chunk, structures);
	}

	@Override
	public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> sets, RandomState random, long seed) {
		// No random villages or strongholds: every location on this map is placed by hand.
		return ChunkGeneratorStructureState.createForFlat(random, seed, getBiomeSource(), Stream.empty());
	}

	@Override
	public void applyCarvers(WorldGenRegion region, long seed, RandomState random, BiomeManager biomes, StructureManager structures, ChunkAccess chunk, GenerationStep.Carving step) {}

	@Override
	public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState random, ChunkAccess chunk) {}

	@Override
	public void spawnOriginalMobs(WorldGenRegion region) {}

	@Override
	public int getGenDepth() {
		return DEPTH;
	}

	@Override
	public int getSeaLevel() {
		return Realm.SEA;
	}

	@Override
	public int getMinY() {
		return MIN_Y;
	}

	@Override
	public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
		int h = Realm.height(x, z);
		return (type == Heightmap.Types.OCEAN_FLOOR || type == Heightmap.Types.OCEAN_FLOOR_WG ? h : Math.max(h, Realm.SEA)) + 1;
	}

	@Override
	public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
		int h = Realm.height(x, z);
		BlockState[] states = new BlockState[Math.max(h, Realm.SEA) - MIN_Y + 1];
		for (int i = 0; i < states.length; i++) states[i] = ground(x, MIN_Y + i, z, h, false);
		return new NoiseColumn(MIN_Y, states);
	}

	@Override
	public void addDebugScreenInfo(List<String> lines, RandomState random, BlockPos pos) {
		lines.add("Rimehold ground: " + Realm.height(pos.getX(), pos.getZ()));
	}
}
