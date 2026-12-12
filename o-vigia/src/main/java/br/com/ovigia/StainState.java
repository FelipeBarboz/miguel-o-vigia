package br.com.ovigia;

/** Fixed-count overlay: repeated hits refresh duration, never increase opacity or coverage. */
public final class StainState {
    public static final int DURATION = 160;
    public static final int FADE_TICKS = 60;
    public static final float MAX_ALPHA = 0.42F;
    private int remaining;
    private int pattern;
    public void hit() { remaining = DURATION; pattern = (pattern + 1) % 8; }
    public void tick() { if (remaining > 0) remaining--; }
    public void clear() { remaining = 0; }
    public int remaining() { return remaining; }
    public int pattern() { return pattern; }
    public float alpha(float tickDelta) {
        return MAX_ALPHA * Math.min(1, Math.max(0, remaining - tickDelta) / FADE_TICKS);
    }
}
