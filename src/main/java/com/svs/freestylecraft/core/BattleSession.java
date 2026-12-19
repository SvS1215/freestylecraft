package com.svs.freestylecraft.core;

import java.util.*;

public class BattleSession {
    public final UUID sessionId = UUID.randomUUID();
    public final String mobEntityId;
    public final MobTier tier;
    public final List<UUID> participants = new ArrayList<>();
    public final Queue<String> prompterLines;

    public int totalScore = 0;
    public int attemptsLeft;
    public boolean isPaused = false;
    public long startTimeMs;
    public long pausedAtMs;
    public long totalPausedMs = 0;

    public BattleSession(String mobEntityId, UUID hostPlayer, Difficulty difficulty) {
        this.mobEntityId = mobEntityId;
        this.tier = MobTier.getTierForMob(mobEntityId);
        this.attemptsLeft = this.tier.maxAttempts;
        this.participants.add(hostPlayer);
        this.prompterLines = PrompterDictionary.generateLines(difficulty);
        this.startTimeMs = System.currentTimeMillis();
    }

    public boolean canJoinCoop(UUID secondPlayer) {
        return participants.size() == 1 && !participants.contains(secondPlayer) && prompterLines.size() >= 4;
    }

    public void addCoopPlayer(UUID secondPlayer) {
        if (canJoinCoop(secondPlayer)) {
            participants.add(secondPlayer);
        }
    }

    public String getCurrentLine() {
        return prompterLines.isEmpty() ? "..." : prompterLines.peek();
    }

    public String popNextLine() {
        if (prompterLines.size() > 1) {
            prompterLines.poll();
        }
        return getCurrentLine();
    }

    public void togglePause() {
        long now = System.currentTimeMillis();
        if (!isPaused) {
            isPaused = true;
            pausedAtMs = now;
        } else {
            isPaused = false;
            totalPausedMs += (now - pausedAtMs);
        }
    }

    public int calculateRhythmBonus(long hitTimeMs) {
        if (isPaused) return 0;
        double beatMs = 60000.0 / tier.bpm;
        double elapsed = (hitTimeMs - startTimeMs) - totalPausedMs;
        double distToNearestBeat = Math.abs((elapsed % beatMs) - (beatMs / 2.0));
        double accuracy = 1.0 - (distToNearestBeat / (beatMs / 2.0));

        if (accuracy > 0.85) return 15;
        if (accuracy > 0.60) return 5;
        return -5;
    }
}
