package dev.rimehold.client;

import dev.rimehold.net.Net;
import dev.rimehold.rpg.PlayerData;
import dev.rimehold.rpg.Skill;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SkillsScreen extends Screen {
	private static final int ROW = 30;
	private final Button[] buttons = new Button[Skill.values().length];

	public SkillsScreen() {
		super(Component.literal("Skills"));
	}

	private int top() {
		return Math.max(30, height / 2 - buttons.length * ROW / 2);
	}

	@Override
	protected void init() {
		for (Skill skill : Skill.values()) {
			int i = skill.ordinal();
			buttons[i] = addRenderableWidget(Button.builder(Component.empty(), b -> RimeholdClient.send(Net.BUY_PERK, i))
				.bounds(width / 2 + 20, top() + i * ROW, 140, 20).build());
		}
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		PlayerData d = RimeholdClient.data;
		for (Skill skill : Skill.values()) {
			int i = skill.ordinal(), rank = d.perks[i];
			boolean maxed = rank >= 3;
			buttons[i].active = !maxed && d.perkPoints > 0 && d.levels[i] >= Skill.PERK_LEVELS[rank];
			buttons[i].setMessage(Component.literal(maxed ? "All perks learned" : skill.perks[rank] + " (" + Skill.PERK_LEVELS[rank] + ")"));
		}
		super.render(g, mouseX, mouseY, delta);
		g.drawCenteredString(font, "Level " + d.level() + "   Perk points: " + d.perkPoints, width / 2, top() - 18, 0xFFFFE08A);
		for (Skill skill : Skill.values()) {
			int i = skill.ordinal(), x = width / 2 - 160, y = top() + i * ROW;
			g.drawString(font, skill.title + "  " + d.levels[i], x, y, 0xFFFFFFFF);
			g.drawString(font, skill.effect, x, y + 10, 0xFF9FB4C0);
			g.fill(x, y + 21, x + 150, y + 23, 0xFF22303A);
			g.fill(x, y + 21, x + Math.min(150, 150 * d.xp[i] / PlayerData.xpNeeded(d.levels[i])), y + 23, 0xFF8FB8CC);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
