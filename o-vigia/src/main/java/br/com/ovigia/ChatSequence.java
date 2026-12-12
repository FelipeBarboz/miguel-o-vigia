package br.com.ovigia;
public final class ChatSequence {
    private static final String[] LINES = {
        "Oh mother god", "Fuck me!!", "Cala boca e não reclama que eu vou cagar na cara",
        "eu vou cagar na sua cara", "vai peida peida peida que eu to ouvindo"
    };
    private int next;
    public String next() { String line = LINES[next]; next = (next + 1) % LINES.length; return line; }
}
