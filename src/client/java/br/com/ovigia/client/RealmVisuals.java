package br.com.ovigia.client;

import br.com.ovigia.MiguelRealm;
import br.com.ovigia.WatcherEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Dimension-scoped sky and camera-facing photographic masks; no vanilla textures are replaced globally. */
public final class RealmVisuals {
    private static final Identifier MIGUEL = Identifier.of("ovigia", "textures/entity/miguel.png");
    private RealmVisuals() {}
    public static void initialize() {
        DimensionRenderingRegistry.registerSkyRenderer(MiguelRealm.WORLD, RealmVisuals::sky);
        DimensionRenderingRegistry.registerCloudRenderer(MiguelRealm.WORLD, context -> {});
        WorldRenderEvents.AFTER_ENTITIES.register(RealmVisuals::faces);
    }
    private static void sky(WorldRenderContext context) {
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, MIGUEL);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        Matrix4f matrix = context.positionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        float s = 64;
        quad(buffer, matrix, new float[][]{{-s,-s,-s},{s,-s,-s},{s,s,-s},{-s,s,-s}});
        quad(buffer, matrix, new float[][]{{s,-s,s},{-s,-s,s},{-s,s,s},{s,s,s}});
        quad(buffer, matrix, new float[][]{{-s,-s,s},{-s,-s,-s},{-s,s,-s},{-s,s,s}});
        quad(buffer, matrix, new float[][]{{s,-s,-s},{s,-s,s},{s,s,s},{s,s,-s}});
        quad(buffer, matrix, new float[][]{{-s,s,-s},{s,s,-s},{s,s,s},{-s,s,s}});
        quad(buffer, matrix, new float[][]{{-s,-s,s},{s,-s,s},{s,-s,-s},{-s,-s,-s}});
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }
    private static void quad(BufferBuilder buffer, Matrix4f matrix, float[][] points) {
        float[][] uv = {{0,1},{1,1},{1,0},{0,0}};
        for (int i = 0; i < 4; i++) buffer.vertex(matrix, points[i][0], points[i][1], points[i][2])
            .texture(uv[i][0], uv[i][1]).color(255,255,255,255);
    }
    private static void faces(WorldRenderContext context) {
        if (!context.world().getRegistryKey().equals(MiguelRealm.WORLD) || context.consumers() == null) return;
        var camera = context.camera();
        Vec3d cameraPos = camera.getPos();
        float delta = context.tickCounter().getTickDelta(false);
        var vertices = context.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(MIGUEL));
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;
        for (var entity : context.world().getEntities()) {
            if (!(entity instanceof MobEntity mob) || entity instanceof WatcherEntity
                || !entity.isAlive() || entity.isInvisible()) continue;
            if (context.frustum() != null && !context.frustum().isVisible(entity.getBoundingBox())) continue;
            // Place a photographic mask at eye height, slightly in front of the head toward the camera.
            // This works for animal, humanoid, flying and aquatic models without replacing their bodies.
            Vec3d head = entity.getLerpedPos(delta).add(0, entity.getStandingEyeHeight(), 0);
            Vec3d offset = cameraPos.subtract(head).normalize().multiply(Math.min(1.5, entity.getWidth() * 0.55) + 0.03);
            Vec3d anchor = head.add(offset).subtract(cameraPos);
            float size = MathHelper.clamp(entity.getWidth() * 0.75F, 0.25F, 1.8F);
            matrices.push();
            matrices.translate(anchor.x, anchor.y, anchor.z);
            matrices.multiply(camera.getRotation());
            var entry = matrices.peek();
            // UV crop uses only Miguel's head from the original PNG; the file itself is unchanged.
            faceVertex(vertices, entry, -size/2, -size/2, .43F, .46F);
            faceVertex(vertices, entry, size/2, -size/2, .64F, .46F);
            faceVertex(vertices, entry, size/2, size/2, .64F, .02F);
            faceVertex(vertices, entry, -size/2, size/2, .43F, .02F);
            matrices.pop();
        }
    }
    private static void faceVertex(VertexConsumer vertices, MatrixStack.Entry matrix, float x, float y, float u, float v) {
        vertices.vertex(matrix, x, y, 0).color(255,255,255,255).texture(u,v)
            .overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(matrix,0,0,1);
    }
}
