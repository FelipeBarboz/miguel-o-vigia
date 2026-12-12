package br.com.ovigia.client;

import br.com.ovigia.OVigia;
import br.com.ovigia.WatcherEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public final class OVigiaClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        MiguelFlowers.initialize();
        MiguelArmorRenderer.initialize();
        RealmVisuals.initialize();
        HorrorVisuals.initialize();
        ChaseMusic.initialize();
        StructureMusic.initialize();
        SanityVisuals.initialize();
        RealmAtmosphere.initialize();
        StainOverlay.initialize();
        net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE
            .putBlock(br.com.ovigia.Totems.POOP_BLOCK, RenderLayer.getCutout());
        EntityRendererRegistry.register(OVigia.WATCHER, MiguelRenderer::new);
    }

    /** Upright camera-facing image, preserving the supplied PNG and its transparency. */
    private static final class MiguelRenderer extends EntityRenderer<WatcherEntity> {
        private static final Identifier TEXTURE = Identifier.of("ovigia", "textures/entity/miguel.png");
        private static final float HEIGHT = 2.7F;
        private static final float HALF_WIDTH = HEIGHT * (1332F / 750F) / 2F;

        MiguelRenderer(EntityRendererFactory.Context context) {
            super(context);
            shadowRadius = 0.35F;
        }
        @Override public Identifier getTexture(WatcherEntity entity) { return TEXTURE; }

        @Override public void render(WatcherEntity entity, float yaw, float tickDelta,
                                     MatrixStack matrices, VertexConsumerProvider consumers, int light) {
            matrices.push();
            var camera = dispatcher.camera.getPos();
            var position = entity.getLerpedPos(tickDelta);
            float facing = (float)Math.atan2(camera.x - position.x, camera.z - position.z);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(facing));
            var vertices = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
            var matrix = matrices.peek();
            vertex(vertices, matrix, -HALF_WIDTH, 0, 0, 1, light);
            vertex(vertices, matrix, HALF_WIDTH, 0, 1, 1, light);
            vertex(vertices, matrix, HALF_WIDTH, HEIGHT, 1, 0, light);
            vertex(vertices, matrix, -HALF_WIDTH, HEIGHT, 0, 0, light);
            matrices.pop();
            super.render(entity, yaw, tickDelta, matrices, consumers, light);
        }
        private static void vertex(VertexConsumer vertices, MatrixStack.Entry matrix,
                                   float x, float y, float u, float v, int light) {
            vertices.vertex(matrix, x, y, 0).color(255, 255, 255, 255).texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrix, 0, 0, 1);
        }
    }
}
