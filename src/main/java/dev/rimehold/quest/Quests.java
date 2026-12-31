package dev.rimehold.quest;

import dev.rimehold.ModItems;
import dev.rimehold.entity.ModEntities;
import dev.rimehold.entity.Npc;
import dev.rimehold.net.Net;
import dev.rimehold.rpg.PlayerData;
import dev.rimehold.rpg.Progression;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The opening quest, "What the Mountain Kept". */
public final class Quests {
	public static final String TITLE = "What the Mountain Kept";
	public static final String[] JOURNAL = {
		"I crawled out of Deepcut Mine alive. Warden Ysolt is waiting outside the entrance.",
		"Ysolt wants word carried to Reeve Odrun in Harrowmere, north along the road.",
		"Bandits in Cutpurse Hollow, west of Harrowmere, stole the barrow seal. Their captain, Vash, carries it.",
		"I have the seal. The Barrow of the Quiet King lies north of Harrowmere by the ice. Whatever is stirring there must be put down.",
		"The Quiet King has fallen, and something spoke to me when he did. Reeve Odrun should hear of it.",
		"The mountain kept a dragon, and it knows my name. For now, Rimehold is mine to explore. (End of chapter one.)"
	};

	private Quests() {}

	public static void init() {
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (!(entity.level() instanceof ServerLevel level)) return;
			EntityType<?> type = entity.getType();
			if (type != ModEntities.BANDIT_CAPTAIN && type != ModEntities.QUIET_KING) return;
			for (ServerPlayer p : level.players()) {
				if (p.distanceToSqr(entity) > 48 * 48) continue;
				PlayerData d = Progression.get(p);
				if (type == ModEntities.BANDIT_CAPTAIN && d.quest <= 2) {
					// Killing Vash early still counts, so nobody can get stuck.
					p.sendSystemMessage(Component.literal("You take a cold stone seal from Vash's belt."));
					advance(p, 3);
				} else if (type == ModEntities.QUIET_KING && d.quest <= 3) {
					d.stillness = true;
					Net.talk(p, "A voice under the ice", "Little survivor. You broke the king I set to watch my door.\n\n"
						+ "Take what he guarded: a breath of the long winter. Use it, and remember who gave it.\n\n(New power: Stillness. Press G.)");
					advance(p, 4);
				}
			}
		});
	}

	private static void advance(ServerPlayer p, int stage) {
		PlayerData d = Progression.get(p);
		if (stage <= d.quest) return;
		d.quest = stage;
		p.sendSystemMessage(Component.literal("Journal updated: " + TITLE + " (J)").withStyle(ChatFormatting.YELLOW));
		Net.sync(p);
	}

	private static void give(ServerPlayer p, Item item, int count) {
		ItemStack stack = new ItemStack(item, count);
		if (!p.getInventory().add(stack)) p.drop(stack, false);
	}

	public static void talk(ServerPlayer p, Npc npc) {
		int q = Progression.get(p).quest;
		String text = switch (npc.role()) {
			case WARDEN -> {
				if (q == 0) {
					give(p, Items.IRON_SWORD, 1);
					give(p, Items.BREAD, 6);
					advance(p, 1);
					yield "You're breathing. Forty went down that shaft this morning, and you're the first to walk out.\n\n"
						+ "They dug too deep. I told the guild there was something sealed in there, and they laughed at me.\n\n"
						+ "Take this sword. Follow the road north to Harrowmere and tell Reeve Odrun the seal is broken.";
				}
				yield q >= 5 ? "It spoke to you? Then keep that quiet. There are people who would worship you for it, and worse ones who wouldn't."
					: "I'll keep the mine mouth. Nothing else is coming out of there on my watch.";
			}
			case REEVE -> {
				if (q == 1) {
					give(p, Items.SHIELD, 1);
					advance(p, 2);
					yield "The seal at Deepcut, broken? Then the one on the old king's barrow is all that's left, and I don't have it.\n\n"
						+ "Captain Vash's crew robbed our shrine three nights ago. They're camped in Cutpurse Hollow, west of here.\n\n"
						+ "Bring the seal back before the barrow wakes. Take my shield. You'll want it.";
				}
				if (q == 3) yield "You got it off Vash? Good. But we've seen lights on the barrow, north by the ice. You're too late to seal it. Go in and finish him.";
				if (q == 4) {
					give(p, ModItems.RIMESTEEL_INGOT, 6);
					give(p, Items.EMERALD, 12);
					advance(p, 5);
					yield "A voice, under the ice. My grandmother used to say the sea here never froze by itself.\n\n"
						+ "There hasn't been a dragon in Rimehold for nine hundred years. If one is awake, it will not be the only one.\n\n"
						+ "Take this rimesteel to Tam. Then rest, while you still can.";
				}
				yield q >= 5 ? "Harrowmere owes you. Stay as long as you like."
					: q == 0 ? "You look half dead. Did you come from the mine? Speak to Warden Ysolt there first." : "Cutpurse Hollow, west along the trail. Watch for Vash's axe.";
			}
			case SMITH -> "Rimesteel's the pale blue ore. Smelt it hot and work it cold.\n\nTwo ingots and a stick for a sword. "
				+ "The big blades take more, but one good swing will put a man on his back.";
			case KEEPER -> "Fire's warm and the soup is mostly soup. Sleep here if you need to.\n\n"
				+ "Folk say the dead walk in the barrow. Folk also say my cooking is good, so make of that what you will.";
		};
		Net.talk(p, npc.role().title, text);
	}
}
