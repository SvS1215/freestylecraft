package com.svs.freestylecraft.core;

public enum JudgeMode {
    FAST_JUDGE("freestylecraft.mode.fast"),
    RHYTHM_ONLY("freestylecraft.mode.rhythm");

    public final String langKey;

    JudgeMode(String langKey) {
        this.langKey = langKey;
    }

    public JudgeMode next() {
        JudgeMode[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
