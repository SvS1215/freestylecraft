package com.svs.freestylecraft.core;

import com.svs.freestylecraft.judge.LocalJudgeService;
import com.svs.freestylecraft.network.NetworkHandler;
import com.svs.freestylecraft.network.S2CSyncBattlePacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BattleManager {
    private static final Map<UUID, BattleSession> ACTIVE_BY_PLAYER = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<String, Integer>> PLAYER_WINS = new ConcurrentHashMap<>();

    public static boolean hasActiveBattle(UUID playerId) {
        return ACTIVE_BY_PLAYER.containsKey(playerId);
    }

    public static void startBattle(ServerPlayer player, String mobId) {
        BattleSession session = new BattleSession(mobId, player.getUUID(), BattleSettings.difficulty);
        ACTIVE_BY_PLAYER.put(player.getUUID(), session);
        player.sendSystemMessage(Component.translatable("freestylecraft.battle.started",
                mobId, session.tier.targetScore, session.tier.bpm));
        syncSession(player.getServer().getPlayerList().getPlayers(), session, true);
    }

    public static boolean joinCoop(ServerPlayer secondPlayer) {
        for (BattleSession session : ACTIVE_BY_PLAYER.values()) {
            if (session.canJoinCoop(secondPlayer.getUUID())) {
                session.addCoopPlayer(secondPlayer.getUUID());
                ACTIVE_BY_PLAYER.put(secondPlayer.getUUID(), session);
                secondPlayer.sendSystemMessage(Component.translatable("freestylecraft.battle.coop_joined"));
                syncSession(secondPlayer.getServer().getPlayerList().getPlayers(), session, true);
                return true;
            }
        }
        secondPlayer.sendSystemMessage(Component.translatable("freestylecraft.battle.coop_failed"));
        return false;
    }

    public static void togglePause(ServerPlayer player) {
        BattleSession session = ACTIVE_BY_PLAYER.get(player.getUUID());
        if (session == null) return;
        session.togglePause();
        syncSession(player.getServer().getPlayerList().getPlayers(), session, true);
    }

    public static void submitLine(ServerPlayer player, String line) {
        BattleSession session = ACTIVE_BY_PLAYER.get(player.getUUID());
        if (session == null || session.isPaused) return;

        int rhythmBonus = session.calculateRhythmBonus(System.currentTimeMillis());

        if (BattleSettings.judgeMode == JudgeMode.FAST_JUDGE) {
            int localScore = LocalJudgeService.evaluateFast(line, session.getCurrentLine());
            applyScoreAndSync(player, session, localScore + rhythmBonus);
        } else {
            applyScoreAndSync(player, session, rhythmBonus);
        }
    }

    private static void applyScoreAndSync(ServerPlayer player, BattleSession session, int delta) {
        session.totalScore += delta;
        session.popNextLine();

        if (session.totalScore >= session.tier.targetScore) {
            for (UUID uuid : session.participants) {
                PLAYER_WINS.computeIfAbsent(uuid, k -> new HashMap<>())
                        .merge(session.mobEntityId, 1, Integer::sum);
                ServerPlayer p = player.getServer().getPlayerList().getPlayer(uuid);
                if (p != null) {
                    p.sendSystemMessage(Component.translatable("freestylecraft.battle.win",
                            session.mobEntityId, session.totalScore));
                }
                ACTIVE_BY_PLAYER.remove(uuid);
            }
            syncSession(player.getServer().getPlayerList().getPlayers(), session, false);
        } else if (session.totalScore < -20) {
            session.attemptsLeft--;
            if (session.attemptsLeft <= 0) {
                for (UUID uuid : session.participants) {
                    ServerPlayer p = player.getServer().getPlayerList().getPlayer(uuid);
                    if (p != null) {
                        p.sendSystemMessage(Component.translatable("freestylecraft.battle.gameover",
                                session.mobEntityId));
                    }
                    ACTIVE_BY_PLAYER.remove(uuid);
                }
                syncSession(player.getServer().getPlayerList().getPlayers(), session, false);
            } else {
                session.totalScore = 0;
                player.sendSystemMessage(Component.translatable("freestylecraft.battle.lose", session.attemptsLeft));
                syncSession(player.getServer().getPlayerList().getPlayers(), session, true);
            }
        } else {
            syncSession(player.getServer().getPlayerList().getPlayers(), session, true);
        }
    }

    public static Map<String, Integer> getWins(UUID playerId) {
        return PLAYER_WINS.getOrDefault(playerId, Collections.emptyMap());
    }

    private static void syncSession(List<ServerPlayer> allPlayers, BattleSession session, boolean active) {
        S2CSyncBattlePacket packet = new S2CSyncBattlePacket(
                active, session.isPaused, session.getCurrentLine(),
                session.totalScore, session.tier.targetScore, session.tier.bpm
        );
        for (UUID uuid : session.participants) {
            allPlayers.stream()
                    .filter(p -> p.getUUID().equals(uuid))
                    .findFirst()
                    .ifPresent(p -> NetworkHandler.sendToPlayer(packet, p));
        }
    }
}
