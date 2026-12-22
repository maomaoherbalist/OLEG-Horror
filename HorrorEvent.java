package dev.oleg.mod.director.core;

/** Event definition. No Minecraft imports: this package is testable with plain Java. */
public enum HorrorEvent {
    FOOTSTEPS(0, 10, 240, 15),
    KNOCK(0, 6, 420, 20),
    DOOR(1, 5, 900, 30),
    NOTE(1, 6, 600, 10),
    WHISPER(1, 5, 600, 25),
    MESSAGE(2, 3, 1200, 20),
    DARKNESS(2, 3, 900, 35);

    public final int minStage;
    public final int weight;
    public final int cooldownSeconds;
    public final int tension;

    HorrorEvent(int minStage, int weight, int cooldownSeconds, int tension) {
        this.minStage = minStage;
        this.weight = weight;
        this.cooldownSeconds = cooldownSeconds;
        this.tension = tension;
    }
}
