package com.svs.freestylecraft.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class BattleHudOverlay {
    public static boolean active = false;
    public static boolean paused = false;
    public static String currentLine = "";
    public static int score = 0;
    public static int targetScore = 50;
    public static int bpm = 100;

    public static final IGuiOverlay HUD_OVERLAY = (gui, graphics, partialTick, width, height) -> {
        if (!active) return;

        Minecraft mc = Minecraft.getInstance();
        int centerX = width / 2;
        int y = height - 85;

        graphics.fill(centerX - 160, y - 12, centerX + 160, y + 36, 0x99000000);

        String prefix = paused ? "[PAUSED] " : "";
        graphics.drawCenteredString(mc.font, prefix + score + " / " + targetScore, centerX, y - 7, 0xFFFFD700);
        graphics.drawCenteredString(mc.font, currentLine, centerX, y + 7, 0xFFFFFFFF);

        int barWidth = 200;
        graphics.fill(centerX - barWidth / 2, y + 24, centerX + barWidth / 2, y + 28, 0xFF444444);
        graphics.fill(centerX - 2, y + 21, centerX + 2, y + 31, 0xFF00FF00);

        if (!paused && bpm > 0) {
            double beatMs = 60000.0 / bpm;
            double progress = (System.currentTimeMillis() % beatMs) / beatMs;
            int cursorX = (centerX - barWidth / 2) + (int) (progress * barWidth);
            graphics.fill(cursorX - 3, y + 21, cursorX + 3, y + 31, 0xFFFF5555);
        }
    };
}
