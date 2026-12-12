package br.com.ovigia;

/** Separate per-player cycle: advance only after a combat creature actually spawns. */
public final class HuntVoiceSequence {
    private int next;
    public int next() {
        int selected = next;
        next = (next + 1) % 3;
        return selected;
    }
}
