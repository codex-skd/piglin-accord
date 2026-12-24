package com.skd.piglinaccord.data;

public final class PiglinEmoteData {

    public static final int DEFAULT_SHAKE_TICKS = 40;

    private int shakeUntil;

    public void startShaking(int tickCount) {
        this.shakeUntil = tickCount + DEFAULT_SHAKE_TICKS;
    }

    public boolean isShaking(int tickCount) {
        return tickCount < this.shakeUntil;
    }
}
