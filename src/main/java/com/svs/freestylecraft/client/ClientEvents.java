package com.svs.freestylecraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.svs.freestylecraft.FreestyleCraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

public class ClientEvents {
    public static final KeyMapping OPEN_MENU_KEY = new KeyMapping(
            "freestylecraft.key.menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "freestylecraft.key.category"
    );

    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll(FreestyleCraft.MOD_ID + "_hud", BattleHudOverlay.HUD_OVERLAY);
    }

    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU_KEY);
    }

    public static class ForgeEvents {
        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event) {
            if (OPEN_MENU_KEY.consumeClick()) {
                Minecraft.getInstance().setScreen(new BattleMenuScreen());
            }
        }
    }
}
