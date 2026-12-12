package br.com.ovigia.client;

import br.com.ovigia.StainPayload;
import br.com.ovigia.StainState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Procedural, translucent brown splashes confined to the outer 22% of each screen side. */
public final class StainOverlay {
    private static final StainState STATE = new StainState();
    private static Object lastWorld;
    private static Object lastPlayer;
    private StainOverlay() {}
    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(StainPayload.ID, (payload, context) ->
            context.client().execute(() -> {
                lastWorld = context.client().world;
                lastPlayer = context.player();
                STATE.hit();
            }));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world != lastWorld || client.player != lastPlayer || client.player == null
                || !client.player.isAlive() || client.player.isSpectator()) STATE.clear();
            lastWorld = client.world;
            lastPlayer = client.player;
            if (!client.isPaused()) STATE.tick();
        });
        HudRenderCallback.EVENT.register((draw, counter) -> render(draw, counter.getTickDelta(false)));
    }
    private static void render(DrawContext draw, float delta) {
        var client = MinecraftClient.getInstance();
        if (client.player == null || !client.player.isAlive() || client.player.isSpectator()
            || client.options.hudHidden || client.currentScreen != null || STATE.remaining() == 0) return;
        float opacity = STATE.alpha(delta);
        int alpha = Math.round(255 * opacity);
        if (alpha == 0) return;
        int width = draw.getScaledWindowWidth(), height = draw.getScaledWindowHeight();
        for (int side = 0; side < 2; side++) for (int index = 0; index < 3; index++) {
            int seed = STATE.pattern() * 7 + index * 3 + side * 11;
            double position = 0.055 + (seed % 3) * 0.018;
            int cx = (int)(width * (side == 0 ? position : 1 - position));
            int cy = (int)(height * (0.17 + index * 0.30 + (seed % 5) * 0.008));
            int rx = Math.max(2, (int)(width * (0.065 + (seed % 3) * 0.012)));
            int ry = Math.max(2, (int)(height * (0.07 + (seed % 4) * 0.009)));
            int color = (alpha << 24) | (index % 2 == 0 ? 0x75401F : 0x633519);
            splash(draw, width, height, cx, cy, rx, ry, seed, color, side);
            // A small separate drip, kept in the same side strip.
            splash(draw, width, height, cx, cy + ry + Math.max(2, ry / 3) + 4, Math.max(2, rx / 7), Math.max(2, ry / 3), seed, color, side);
        }
    }
    private static void splash(DrawContext draw, int width, int height, int cx, int cy,
                               int rx, int ry, int seed, int color, int side) {
        for (int dy = -ry; dy <= ry; dy++) {
            double unit = dy / (double)ry;
            double edge = 0.83 + 0.11 * Math.sin(unit * 13 + seed) + 0.06 * Math.sin(unit * 27 + seed);
            int half = (int)(rx * Math.sqrt(Math.max(0, 1 - unit * unit)) * edge);
            int x1 = Math.max(side == 0 ? 0 : (int)Math.ceil(width * 0.78), cx - half);
            int x2 = Math.min(side == 0 ? (int)(width * 0.22) : width, cx + half + 1);
            int y = cy + dy;
            if (x2 > x1 && y >= 0 && y < height) draw.fill(x1, y, x2, y + 1, color);
        }
    }
}
