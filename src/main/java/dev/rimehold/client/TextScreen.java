package dev.rimehold.client;

import dev.rimehold.quest.Quests;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Used for both conversations and the journal. */
public class TextScreen extends Screen {
	private final String text;

	public TextScreen(String title, String text) {
		super(Component.literal(title));
		this.text = text;
	}

	public static TextScreen journal() {
		int stage = Math.min(RimeholdClient.data.quest, Quests.JOURNAL.length - 1);
		StringBuilder s = new StringBuilder("NOW: ").append(Quests.JOURNAL[stage]);
		if (stage > 0) s.append("\n\nEarlier:");
		for (int i = stage - 1; i >= 0; i--) s.append("\n- ").append(Quests.JOURNAL[i]);
		return new TextScreen(Quests.TITLE, s.toString());
	}

	@Override
	protected void init() {
		addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose()).bounds(width / 2 - 50, height - 34, 100, 20).build());
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.renderBackground(g, mouseX, mouseY, delta);
		int w = Math.min(340, width - 20);
		g.fill(width / 2 - w / 2, 20, width / 2 + w / 2, height - 42, 0xD0141C26);
		g.fill(width / 2 - w / 2, 20, width / 2 + w / 2, 21, 0xFF8FB8CC);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		int w = Math.min(340, width - 20);
		g.drawCenteredString(font, title, width / 2, 30, 0xFFBFE3F2);
		g.drawWordWrap(font, Component.literal(text), width / 2 - w / 2 + 12, 48, w - 24, 0xFFE6E6E6);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
