package dev.rimehold.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.rimehold.Rimehold;
import dev.rimehold.entity.ModEntities;
import dev.rimehold.entity.Npc;
import dev.rimehold.net.Net;
import dev.rimehold.rpg.PlayerData;
import java.util.Locale;
import java.util.function.Function;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import org.lwjgl.glfw.GLFW;

public class RimeholdClient implements ClientModInitializer {
	public static PlayerData data = new PlayerData();

	private static KeyMapping key(String name, int code) {
		return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.rimehold." + name, InputConstants.Type.KEYSYM, code, "key.categories.rimehold"));
	}

	@Override
	public void onInitializeClient() {
		KeyMapping power = key("power_attack", GLFW.GLFW_KEY_R);
		KeyMapping stillness = key("stillness", GLFW.GLFW_KEY_G);
		KeyMapping skills = key("skills", GLFW.GLFW_KEY_K);
		KeyMapping journal = key("journal", GLFW.GLFW_KEY_J);

		human(ModEntities.DRAUGR, e -> "draugr");
		human(ModEntities.BANDIT, e -> "bandit");
		human(ModEntities.BANDIT_CAPTAIN, e -> "bandit_captain");
		human(ModEntities.QUIET_KING, e -> "quiet_king");
		human(ModEntities.NPC, e -> ((Npc) e).role().name().toLowerCase(Locale.ROOT));

		ClientPlayNetworking.registerGlobalReceiver(Net.Sync.TYPE, (payload, context) -> data = PlayerData.fromTag(payload.tag()));
		ClientPlayNetworking.registerGlobalReceiver(Net.Dialogue.TYPE, (payload, context) ->
			context.client().setScreen(new TextScreen(payload.speaker(), payload.text())));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (mc.player == null) return;
			if (data.stamina <= 0 && !mc.player.isCreative()) mc.player.setSprinting(false);
			while (power.consumeClick()) send(Net.POWER_ATTACK, 0);
			while (stillness.consumeClick()) send(Net.STILLNESS, 0);
			while (skills.consumeClick()) mc.setScreen(new SkillsScreen());
			while (journal.consumeClick()) mc.setScreen(TextScreen.journal());
		});
		HudRenderCallback.EVENT.register((graphics, delta) -> hud(graphics));
	}

	static void send(int kind, int arg) {
		if (ClientPlayNetworking.canSend(Net.Action.TYPE)) ClientPlayNetworking.send(new Net.Action(kind, arg));
	}

	private static void hud(GuiGraphics g) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui || mc.player.isSpectator() || mc.player.isCreative()) return;
		if (data.stamina >= data.maxStamina()) return;
		int w = 82, x = g.guiWidth() / 2 - w / 2, y = g.guiHeight() - 66;
		g.fill(x - 1, y - 1, x + w + 1, y + 4, 0xC0101820);
		g.fill(x, y, x + (int) (w * data.stamina / data.maxStamina()), y + 3, 0xFF6FBF73);
	}

	private static <T extends Mob> void human(net.minecraft.world.entity.EntityType<T> type, Function<T, String> texture) {
		EntityRendererRegistry.register(type, context -> new HumanRenderer<>(context, texture));
	}

	private static class HumanRenderer<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
		private final Function<T, String> texture;

		HumanRenderer(EntityRendererProvider.Context context, Function<T, String> texture) {
			super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5f);
			this.texture = texture;
		}

		@Override
		public ResourceLocation getTextureLocation(T entity) {
			return Rimehold.id("textures/entity/" + texture.apply(entity) + ".png");
		}
	}
}
