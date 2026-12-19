package com.svs.freestylecraft.network;

import com.svs.freestylecraft.FreestyleCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class NetworkHandler {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(FreestyleCraft.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals
    );

    private static int id = 0;

    public static void register() {
        CHANNEL.messageBuilder(S2CSyncBattlePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(S2CSyncBattlePacket::new)
                .encoder(S2CSyncBattlePacket::toBytes)
                .consumerMainThread(S2CSyncBattlePacket::handle)
                .add();

        CHANNEL.messageBuilder(C2STogglePausePacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(C2STogglePausePacket::new)
                .encoder(C2STogglePausePacket::toBytes)
                .consumerMainThread(C2STogglePausePacket::handle)
                .add();
    }

    public static void sendToPlayer(Object msg, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    public static void sendToServer(Object msg) {
        CHANNEL.sendToServer(msg);
    }
}
