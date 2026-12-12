package br.com.ovigia.client;

import br.com.ovigia.MiguelRealm;
import br.com.ovigia.RealmIntroState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** Client-only hallucinations: no hitboxes, AI, damage, server entities or change to encounter tension. */
public final class RealmAtmosphere {
    private static final Identifier TEXTURE = Identifier.of("ovigia", "textures/entity/miguel.png");
    private static final Identifier SOUND = Identifier.of("ovigia", "miguel_distorcido");
    private static final RealmIntroState INTRO = new RealmIntroState();
    private static Object lastWorld;
    private static Object lastPlayer;
    private static PositionedSoundInstance sound;
    private static long effectTicks;
    private RealmAtmosphere() {}

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!inRealm(client) || !client.player.isAlive()) {
                reset(client);
                return;
            }
            if (lastWorld != client.world || lastPlayer != client.player) {
                reset(client);
                lastWorld = client.world;
                lastPlayer = client.player;
                INTRO.enter();
                sound = new PositionedSoundInstance(SOUND, SoundCategory.RECORDS, 0.7F, 1,
                    net.minecraft.util.math.random.Random.create(), false, 0,
                    SoundInstance.AttenuationType.NONE, 0, 0, 0, true);
                client.getSoundManager().play(sound);
            } else if (!client.isPaused()) {
                INTRO.tick();
                effectTicks++;
                if (!INTRO.active()) stopSound(client);
            }
        });
        WorldRenderEvents.AFTER_ENTITIES.register(RealmAtmosphere::orbit);
        HudRenderCallback.EVENT.register((draw, counter) -> vhs(draw, counter.getTickDelta(false)));
    }
    private static boolean inRealm(MinecraftClient client) {
        return client.player != null && client.world != null && client.world.getRegistryKey().equals(MiguelRealm.WORLD);
    }
    private static void stopSound(MinecraftClient client) {
        if (sound != null) { client.getSoundManager().stop(sound); sound = null; }
    }
    private static void reset(MinecraftClient client) {
        INTRO.leave(); stopSound(client); lastWorld = null; lastPlayer = null; effectTicks = 0;
    }
    private static void orbit(WorldRenderContext context) {
        var client = MinecraftClient.getInstance();
        if (!inRealm(client) || !client.player.isAlive() || !INTRO.active()
            || context.matrixStack() == null || context.consumers() == null) return;
        float delta = context.tickCounter().getTickDelta(false);
        float time = INTRO.elapsed(delta);
        Vec3d center = client.player.getLerpedPos(delta);
        Vec3d camera = context.camera().getPos();
        var vertices = context.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        MatrixStack matrices = context.matrixStack();
        float height = 2.4F, halfWidth = height * (1332F / 750F) / 2;
        for (int i = 0; i < 6; i++) {
            double angle = i * Math.PI / 3 + time * Math.PI * 2 / 70;
            double x = center.x + Math.cos(angle) * 4.2;
            double z = center.z + Math.sin(angle) * 4.2;
            double y = center.y + 0.2 + Math.sin(time * 0.08 + i) * 0.15;
            matrices.push();
            matrices.translate(x - camera.x, y - camera.y, z - camera.z);
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotation((float)Math.atan2(camera.x - x, camera.z - z)));
            var matrix = matrices.peek();
            vertex(vertices, matrix, -halfWidth, 0, 0, 1);
            vertex(vertices, matrix, halfWidth, 0, 1, 1);
            vertex(vertices, matrix, halfWidth, height, 1, 0);
            vertex(vertices, matrix, -halfWidth, height, 0, 0);
            matrices.pop();
        }
    }
    private static void vertex(VertexConsumer vertices, MatrixStack.Entry matrix, float x, float y, float u, float v) {
        vertices.vertex(matrix, x, y, 0).color(255,255,255,255).texture(u,v)
            .overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(matrix,0,0,1);
    }
    private static void vhs(DrawContext draw, float delta) {
        var client = MinecraftClient.getInstance();
        if (!inRealm(client) || !client.player.isAlive() || client.currentScreen != null || client.options.hudHidden) return;
        int w = draw.getScaledWindowWidth(), h = draw.getScaledWindowHeight();
        // Restrained transparent tint, scanlines and small noise flecks preserve the view.
        draw.fill(0,0,w,h,0x07182B23);
        for (int y = 0; y < h; y += 4) draw.fill(0,y,w,y+1,0x16000000);
        int band = Math.floorMod((int)effectTicks * 2, h + 24) - 24;
        for (int y = Math.max(0,band); y < Math.min(h,band+18); y++)
            draw.fill(0,y,w,y+1,0x0C9DA99A);
        var random = new java.util.Random(effectTicks / 2);
        for (int i = 0; i < 70; i++) {
            int x = random.nextInt(Math.max(1,w)), y = random.nextInt(Math.max(1,h));
            draw.fill(x,y,Math.min(w,x+1+random.nextInt(3)),y+1,0x268E9A8E);
        }
        draw.fill(0,0,Math.min(3,w),h,0x304C163C);
        draw.fill(Math.max(0,w-3),0,w,h,0x30184E5A);
        if (INTRO.active()) {
            // A smooth two-second brightness cycle, not abrupt full-screen flashes.
            double wave = 0.5 - 0.5 * Math.cos(INTRO.elapsed(delta) * Math.PI * 2 / 40);
            int alpha = (int)(18 * wave);
            draw.fill(0,0,w,h,(alpha << 24) | 0xACBBA5);
        }
    }
}
