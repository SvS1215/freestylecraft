package com.svs.freestylecraft.client;

import com.svs.freestylecraft.core.BattleSettings;
import com.svs.freestylecraft.network.C2STogglePausePacket;
import com.svs.freestylecraft.network.NetworkHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BattleMenuScreen extends Screen {
    public BattleMenuScreen() {
        super(Component.translatable("freestylecraft.menu.title"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 45;

        addRenderableWidget(Button.builder(
                Component.translatable(BattleSettings.judgeMode.langKey),
                btn -> {
                    BattleSettings.judgeMode = BattleSettings.judgeMode.next();
                    btn.setMessage(Component.translatable(BattleSettings.judgeMode.langKey));
                }).bounds(centerX - 100, startY, 200, 20).build());

        addRenderableWidget(Button.builder(
                Component.translatable(BattleSettings.difficulty.langKey),
                btn -> {
                    BattleSettings.difficulty = BattleSettings.difficulty.next();
                    btn.setMessage(Component.translatable(BattleSettings.difficulty.langKey));
                }).bounds(centerX - 100, startY + 26, 200, 20).build());

        addRenderableWidget(Button.builder(
                Component.translatable(BattleHudOverlay.paused ? "freestylecraft.battle.resume" : "freestylecraft.battle.pause"),
                btn -> {
                    NetworkHandler.sendToServer(new C2STogglePausePacket());
                    this.onClose();
                }).bounds(centerX - 100, startY + 52, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 70, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
