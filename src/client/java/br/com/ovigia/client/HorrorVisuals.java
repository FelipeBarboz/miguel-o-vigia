package br.com.ovigia.client;

import br.com.ovigia.HorrorPayload;
import br.com.ovigia.ModItems;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;

/** Visual-only ghosts, intentionally no entity IDs, collision, attacks or damage packets. */
public final class HorrorVisuals {
    private static final Identifier PNG = Identifier.of("ovigia", "textures/entity/miguel.png");
    private static final int ORBIT_TICKS = 60;
    private static final double ORBIT_RADIUS = 5.0;
    private static final class Ghost {
        Vec3d position, previous;
        final double startingAngle;
        int age;
        Ghost(Vec3d center, double angle) {
            startingAngle = angle;
            position = previous = orbitPosition(center, angle);
        }
    }
    private static final ArrayList<Ghost> GHOSTS = new ArrayList<>();
    private static Object world, player;
    private static int flash;
    private static PositionedSoundInstance scream;
    private HorrorVisuals() {}
    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(HorrorPayload.ID, (payload, context) -> context.client().execute(() -> {
            var client = context.client();
            if (client.player == null || !client.player.isAlive()) return;
            if (world != client.world || player != client.player) clear(client);
            world = client.world; player = client.player;
            if (payload.kind() == 0) {
                flash = 12;
                if (scream != null) client.getSoundManager().stop(scream);
                scream = PositionedSoundInstance.master(ModItems.SCREAM, 1, 0.65F);
                client.getSoundManager().play(scream);
            } else if (payload.kind() == 1) {
                GHOSTS.clear();
                double yaw = Math.toRadians(client.player.getYaw());
                for (int i = 0; i < 5; i++) GHOSTS.add(new Ghost(client.player.getPos(),
                    yaw + i * Math.PI * 2 / 5));
            }
        }));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world != world || client.player != player || client.player == null
                || !client.player.isAlive() || client.player.isSpectator()) { clear(client); return; }
            if (client.isPaused()) return;
            if (flash > 0) flash--;
            var iterator = GHOSTS.iterator();
            while (iterator.hasNext()) {
                var ghost = iterator.next();
                if (++ghost.age > 200) { iterator.remove(); continue; }
                ghost.previous = ghost.position;
                if (ghost.age <= ORBIT_TICKS) {
                    // Keep the circle centered on the moving player, then charge from all sides.
                    ghost.position = orbitPosition(client.player.getPos(),
                        ghost.startingAngle + ghost.age * Math.PI * 2 / ORBIT_TICKS);
                    continue;
                }
                Vec3d delta = client.player.getPos().subtract(ghost.position);
                if (delta.lengthSquared() < 0.85 * 0.85) { iterator.remove(); continue; }
                ghost.position = ghost.position.add(delta.normalize().multiply(Math.min(0.55, delta.length())));
                if (ghost.position.squaredDistanceTo(client.player.getPos()) < 0.85 * 0.85) iterator.remove();
            }
        });
        HudRenderCallback.EVENT.register((draw, counter) -> {
            var client = MinecraftClient.getInstance();
            if (flash <= 0 || client.player == null || client.currentScreen != null || client.options.hudHidden) return;
            int w = draw.getScaledWindowWidth(), h = draw.getScaledWindowHeight();
            draw.fill(0,0,w,h,0xEF080606);
            draw.drawTexture(PNG,0,0,w,h,0F,0F,1332,750,1332,750);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (GHOSTS.isEmpty() || context.consumers() == null || context.matrixStack() == null) return;
            var matrices = context.matrixStack();
            var vertices = context.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(PNG));
            Vec3d camera = context.camera().getPos();
            float delta = context.tickCounter().getTickDelta(false);
            for (Ghost ghost : GHOSTS) {
                Vec3d pos = ghost.previous.lerp(ghost.position, delta);
                matrices.push();
                matrices.translate(pos.x-camera.x,pos.y-camera.y,pos.z-camera.z);
                matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotation((float)Math.atan2(camera.x-pos.x,camera.z-pos.z)));
                float half = 2.7F * (1332F/750F)/2;
                vertex(vertices,matrices.peek(),-half,0,0,1);
                vertex(vertices,matrices.peek(),half,0,1,1);
                vertex(vertices,matrices.peek(),half,2.7F,1,0);
                vertex(vertices,matrices.peek(),-half,2.7F,0,0);
                matrices.pop();
            }
        });
    }
    private static Vec3d orbitPosition(Vec3d center, double angle) {
        return center.add(-Math.sin(angle) * ORBIT_RADIUS, 0, Math.cos(angle) * ORBIT_RADIUS);
    }
    private static void vertex(VertexConsumer vertices, MatrixStack.Entry matrix,float x,float y,float u,float v) {
        vertices.vertex(matrix,x,y,0).color(255,255,255,255).texture(u,v)
            .overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(matrix,0,0,1);
    }
    private static void clear(MinecraftClient client) {
        GHOSTS.clear(); flash=0;
        if (scream != null) client.getSoundManager().stop(scream);
        scream=null; world=client.world; player=client.player;
    }
}
