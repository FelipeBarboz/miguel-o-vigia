package br.com.ovigia;

public final class SanityState {
    private int value = 100;
    public int value() { return value; }
    public void lose(int amount) { value = Math.max(0, value - Math.max(0, amount)); }
    public void recover(int amount) { value = Math.min(100, value + Math.max(0, amount)); }
    public float intensity() { return (100 - value) / 100F; }
}
