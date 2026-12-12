package br.com.ovigia;

/** Ten seconds of entry effects; entering again starts a fresh sequence. */
public final class RealmIntroState {
    public static final int DURATION = 200;
    private int remaining;
    public void enter() { remaining = DURATION; }
    public void tick() { if (remaining > 0) remaining--; }
    public void leave() { remaining = 0; }
    public boolean active() { return remaining > 0; }
    public int remaining() { return remaining; }
    public float elapsed(float delta) { return Math.min(DURATION, DURATION - remaining + delta); }
}
