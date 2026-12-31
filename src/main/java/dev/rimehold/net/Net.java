package dev.rimehold.net;

import dev.rimehold.Rimehold;
import dev.rimehold.rpg.Combat;
import dev.rimehold.rpg.Progression;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class Net {
	public static final int POWER_ATTACK = 0, STILLNESS = 1, BUY_PERK = 2;

	public record Sync(CompoundTag tag) implements CustomPacketPayload {
		public static final Type<Sync> TYPE = new Type<>(Rimehold.id("sync"));
		public static final StreamCodec<ByteBuf, Sync> CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, Sync::tag, Sync::new);
		@Override public Type<Sync> type() { return TYPE; }
	}

	public record Dialogue(String speaker, String text) implements CustomPacketPayload {
		public static final Type<Dialogue> TYPE = new Type<>(Rimehold.id("dialogue"));
		public static final StreamCodec<ByteBuf, Dialogue> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, Dialogue::speaker, ByteBufCodecs.STRING_UTF8, Dialogue::text, Dialogue::new);
		@Override public Type<Dialogue> type() { return TYPE; }
	}

	public record Action(int kind, int arg) implements CustomPacketPayload {
		public static final Type<Action> TYPE = new Type<>(Rimehold.id("action"));
		public static final StreamCodec<ByteBuf, Action> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, Action::kind, ByteBufCodecs.VAR_INT, Action::arg, Action::new);
		@Override public Type<Action> type() { return TYPE; }
	}

	private Net() {}

	public static void init() {
		PayloadTypeRegistry.playS2C().register(Sync.TYPE, Sync.CODEC);
		PayloadTypeRegistry.playS2C().register(Dialogue.TYPE, Dialogue.CODEC);
		PayloadTypeRegistry.playC2S().register(Action.TYPE, Action.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Action.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			switch (payload.kind()) {
				case POWER_ATTACK -> Combat.powerAttack(player);
				case STILLNESS -> Combat.stillness(player);
				case BUY_PERK -> Progression.buyPerk(player, payload.arg());
				default -> { }
			}
		});
	}

	public static void sync(ServerPlayer player) {
		if (player.connection != null && ServerPlayNetworking.canSend(player, Sync.TYPE)) {
			ServerPlayNetworking.send(player, new Sync(Progression.get(player).toTag()));
		}
	}

	public static void talk(ServerPlayer player, String speaker, String text) {
		if (ServerPlayNetworking.canSend(player, Dialogue.TYPE)) {
			ServerPlayNetworking.send(player, new Dialogue(speaker, text));
		}
	}
}
