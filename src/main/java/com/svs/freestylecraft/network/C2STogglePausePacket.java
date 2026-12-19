package com.svs.freestylecraft.network;

import com.svs.freestylecraft.core.BattleManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2STogglePausePacket {
    public C2STogglePausePacket() {}
    public C2STogglePausePacket(FriendlyByteBuf buf) {}
    public void toBytes(FriendlyByteBuf buf) {}

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                BattleManager.togglePause(player);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
