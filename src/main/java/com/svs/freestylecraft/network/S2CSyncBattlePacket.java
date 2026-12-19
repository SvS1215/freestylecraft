package com.svs.freestylecraft.network;

import com.svs.freestylecraft.client.BattleHudOverlay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CSyncBattlePacket {
    private final boolean active;
    private final boolean paused;
    private final String currentLine;
    private final int score;
    private final int targetScore;
    private final int bpm;

    public S2CSyncBattlePacket(boolean active, boolean paused, String currentLine, int score, int targetScore, int bpm) {
        this.active = active;
        this.paused = paused;
        this.currentLine = currentLine;
        this.score = score;
        this.targetScore = targetScore;
        this.bpm = bpm;
    }

    public S2CSyncBattlePacket(FriendlyByteBuf buf) {
        this.active = buf.readBoolean();
        this.paused = buf.readBoolean();
        this.currentLine = buf.readUtf();
        this.score = buf.readInt();
        this.targetScore = buf.readInt();
        this.bpm = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(active);
        buf.writeBoolean(paused);
        buf.writeUtf(currentLine);
        buf.writeInt(score);
        buf.writeInt(targetScore);
        buf.writeInt(bpm);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            BattleHudOverlay.active = active;
            BattleHudOverlay.paused = paused;
            BattleHudOverlay.currentLine = currentLine;
            BattleHudOverlay.score = score;
            BattleHudOverlay.targetScore = targetScore;
            BattleHudOverlay.bpm = bpm;
        });
        ctx.get().setPacketHandled(true);
    }
}
