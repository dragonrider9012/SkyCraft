package dev.rimehold;

import dev.rimehold.entity.ModEntities;
import dev.rimehold.net.Net;
import dev.rimehold.quest.Quests;
import dev.rimehold.rpg.Combat;
import dev.rimehold.rpg.PlayerData;
import dev.rimehold.rpg.Progression;
import dev.rimehold.world.Director;
import dev.rimehold.world.Realm;
import dev.rimehold.world.RealmGenerator;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Rimehold implements ModInitializer {
	public static final String ID = "rimehold";
	public static final Logger LOG = LoggerFactory.getLogger(ID);

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(ID, path);
	}

	@Override
	public void onInitialize() {
		ModItems.init();
		ModEntities.init();
		Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("realm"), RealmGenerator.CODEC);
		Progression.init();
		Director.init();
		Net.init();
		Combat.init();
		Quests.init();

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			Progression.applyHealth(handler.player);
			Net.sync(handler.player);
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			Progression.applyHealth(newPlayer);
			if (!alive) newPlayer.setHealth(newPlayer.getMaxHealth());
			Net.sync(newPlayer);
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ServerLevel realm = server.getLevel(Realm.LEVEL);
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				Combat.tick(p);
				PlayerData d = Progression.get(p);
				if (!d.arrived && p.tickCount > 20 && realm != null) arrive(p, d, realm);
			}
			if (realm != null) Director.tick(realm);
		});
		if (System.getenv("RIMEHOLD_SMOKE") != null) ServerLifecycleEvents.SERVER_STARTED.register(SmokeTest::run);
	}

	private static void arrive(ServerPlayer p, PlayerData d, ServerLevel realm) {
		d.arrived = true;
		p.teleportTo(realm, Realm.START.getX() + 0.5, Realm.START.getY(), Realm.START.getZ() + 0.5, 180, 0);
		p.setRespawnPosition(Realm.LEVEL, Realm.START, 180, true, false);
		p.sendSystemMessage(Component.literal("Dust and cold air. You are out of the mine. R: power attack, K: skills, J: journal."));
		Net.sync(p);
	}
}
