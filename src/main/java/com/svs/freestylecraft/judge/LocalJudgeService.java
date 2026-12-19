package com.svs.freestylecraft.judge;

public class LocalJudgeService {
    public static int evaluateFast(String input, String targetLine) {
        if (input == null || input.trim().isEmpty()) return -10;
        String cleanIn = input.trim().toLowerCase();
        String cleanTarget = targetLine.trim().toLowerCase();

        if (cleanIn.equals(cleanTarget)) return 25;

        String[] inWords = cleanIn.split("\\s+");
        String[] targetWords = cleanTarget.split("\\s+");

        int matches = 0;
        for (String w : inWords) {
            for (String tw : targetWords) {
                if (w.equals(tw)) {
                    matches++;
                    break;
                }
            }
        }

        if (matches >= 2) return 15;
        if (inWords.length >= 3) return 8;
        return -5;
    }
}
