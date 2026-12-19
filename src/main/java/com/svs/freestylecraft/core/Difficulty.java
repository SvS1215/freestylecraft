package com.svs.freestylecraft.core;

public enum Difficulty {
    EASY("freestylecraft.difficulty.easy"),
    NORMAL("freestylecraft.difficulty.normal"),
    HARD("freestylecraft.difficulty.hard");

    public final String langKey;

    Difficulty(String langKey) {
        this.langKey = langKey;
    }

    public Difficulty next() {
        Difficulty[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
