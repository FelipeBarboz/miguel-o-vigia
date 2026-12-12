package br.com.ovigia.client;

import br.com.ovigia.SanityPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

public final class SanityVisuals {
    private static int value = 100;
    private static float intensity;
    private static PostEffectProcessor effect;
    private static int width, height;
    private static boolean failed;
    private static net.minecraft.client.sound.PositionedSoundInstance zeroSound;
    private static boolean loopWanted;
    private SanityVisuals() {}
    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(SanityPayload.ID, (payload, context) ->
            context.client().execute(() -> value = Math.clamp(payload.value(), 0, 100)));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null || !client.player.isAlive()) {
                value = 100; intensity = 0; close(); stopZeroSound(client);
            } else {
                if (!client.isPaused()) intensity += ((100 - value) / 100F - intensity) * 0.12F;
                if (value == 0 && !loopWanted) {
                    zeroSound = new net.minecraft.client.sound.PositionedSoundInstance(
                        Identifier.of("ovigia", "sanidade_zero"), net.minecraft.sound.SoundCategory.AMBIENT,
                        0.12F, 1, net.minecraft.util.math.random.Random.create(), true, 0,
                        net.minecraft.client.sound.SoundInstance.AttenuationType.NONE, 0, 0, 0, true);
                    client.getSoundManager().play(zeroSound);
                    loopWanted = true;
                } else if (value > 0) stopZeroSound(client);
            }
        });
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override public Identifier getFabricId() { return Identifier.of("ovigia", "sanity_reload"); }
            @Override public void reload(ResourceManager manager) {
                MinecraftClient.getInstance().execute(() -> { close(); failed = false; stopZeroSound(MinecraftClient.getInstance()); });
            }
        });
        WorldRenderEvents.LAST.register(context -> {
            var client = MinecraftClient.getInstance();
            if (intensity < 0.005F || client.player == null || !client.player.isAlive()
                || client.currentScreen != null || failed) return;
            try {
                if (effect == null) {
                    effect = new PostEffectProcessor(client.getTextureManager(), client.getResourceManager(),
                        client.getFramebuffer(), Identifier.of("ovigia", "shaders/post/sanity.json"));
                    width = 0; height = 0;
                }
                int w = client.getWindow().getFramebufferWidth(), h = client.getWindow().getFramebufferHeight();
                if (w != width || h != height) { effect.setupDimensions(w,h); width = w; height = h; }
                effect.setUniforms("Strength", intensity);
                effect.setUniforms("Clock", (context.world().getTime() % 24000 + context.tickCounter().getTickDelta(false)) / 20F);
                effect.render(context.tickCounter().getTickDelta(false));
            } catch (Exception exception) {
                failed = true; close();
                org.slf4j.LoggerFactory.getLogger("ovigia").error("Não foi possível carregar o efeito de sanidade", exception);
            } finally {
                client.getFramebuffer().beginWrite(true);
                com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
                com.mojang.blaze3d.systems.RenderSystem.depthMask(true);
            }
        });
        HudRenderCallback.EVENT.register((draw, counter) -> {
            var client = MinecraftClient.getInstance();
            if (client.player == null || !client.player.isAlive() || client.options.hudHidden || client.currentScreen != null) return;
            int color = value > 60 ? 0xFF80C69A : value > 30 ? 0xFFD9B66F : 0xFFCA6F6F;
            draw.fill(7,7,111,29,0x99000000);
            draw.drawTextWithShadow(client.textRenderer, net.minecraft.text.Text.translatable("hud.ovigia.sanity", value),10,9,color);
            draw.fill(10,22,108,25,0xFF343434);
            draw.fill(10,22,10 + Math.round(98 * value / 100F),25,color);
        });
    }
    private static void stopZeroSound(MinecraftClient client) {
        if (zeroSound != null) client.getSoundManager().stop(zeroSound);
        zeroSound = null; loopWanted = false;
    }
    private static void close() {
        if (effect != null) { effect.close(); effect = null; }
    }
}
