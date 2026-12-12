package br.com.ovigia;

/** Server-side tension clock; tick once per second, independently for each player. */
public final class EncounterProgress {
    public static final int MAX_POWER = 6;
    private int power;
    private int tension;
    private int cooldown = 60;
    private int apparitions;
    private int nextApparition = 25;

    public void tick(boolean exposed, double distance, boolean sprinting) {
        if (cooldown > 0) { cooldown--; return; }
        if (!exposed) { tension = Math.max(0, tension - 4); return; }
        tension += 1 + (distance > 0.5 ? 1 : 0) + (sprinting ? 1 : 0);
    }
    public boolean wantsApparition() { return cooldown == 0 && tension >= nextApparition && apparitions < 3; }
    public boolean wantsHunt() { return cooldown == 0 && tension >= 150 && apparitions >= 3; }
    public void manifested() { power = Math.min(MAX_POWER, power + 1); }
    public int power() { return power; }
    public boolean atLimit() { return power >= MAX_POWER; }
    public static double speedAt(int level) { return 0.50 + 0.04 * Math.max(0, Math.min(MAX_POWER, level)); }
    public static double damageAt(int level) { return 10 + 2 * Math.max(0, Math.min(MAX_POWER, level)); }
    public void frighten() { tension += 45; cooldown = Math.min(cooldown, 10); }
    public static double aggressiveSpeedAt(int level, boolean zero) { return Math.min(0.74, speedAt(level) * (zero ? 1.18 : 1)); }
    public static double aggressiveDamageAt(int level, boolean zero) { return Math.min(22, damageAt(level) + (zero ? 2 : 0)); }
    public void musicStopped() { tension += 200; apparitions = 3; cooldown = 10; }
    public void provokedByTotem() { cooldown = 0; tension += 60; appeared(); }
    public void appeared() { apparitions = Math.min(3, apparitions + 1); nextApparition = tension + 35; }
    public void rest() { tension = 0; apparitions = 0; nextApparition = 25; cooldown = 180; }
    public int tension() { return tension; }
    public int cooldown() { return cooldown; }
    public int apparitions() { return apparitions; }
}
