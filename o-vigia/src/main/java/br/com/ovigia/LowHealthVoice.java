package br.com.ovigia;

/** One cue per creature, only after a surviving hit leaves it at most one-quarter health. */
public final class LowHealthVoice {
    private boolean played;
    public boolean trigger(float health, float maximum) {
        if (played || maximum <= 0 || health <= 0 || health > maximum * 0.25F) return false;
        played = true;
        return true;
    }
}
