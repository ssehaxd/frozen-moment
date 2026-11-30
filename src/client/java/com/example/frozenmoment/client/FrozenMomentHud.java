package com.example.frozenmoment.client;

import com.example.frozenmoment.FrozenMoment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

final class FrozenMomentHud {
	private static final Component TITLE = Component.translatable("hud.frozenmoment.title");
	private static final Component HINT = Component.translatable("hud.frozenmoment.hint");
	private static final int TITLE_COLOR = 0xFFFFFFFF;
	private static final int HINT_COLOR = 0xFFAAAAAA;
	private static final int TOP_MARGIN = 6;

	private FrozenMomentHud() {
	}

	static void register() {
		HudElementRegistry.addLast(FrozenMoment.id("frozen_moment"), FrozenMomentHud::render);
	}

	private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		if (!FrozenMomentClientState.isActive()) {
			return;
		}

		Font font = Minecraft.getInstance().font;
		int centerX = graphics.guiWidth() / 2;
		graphics.drawCenteredString(font, TITLE, centerX, TOP_MARGIN, TITLE_COLOR);
		graphics.drawCenteredString(font, HINT, centerX, TOP_MARGIN + font.lineHeight + 2, HINT_COLOR);
	}
}
