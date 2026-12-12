package br.com.ovigia.client;

import br.com.ovigia.MiguelEquipment;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

/** Animated armor cuboids map every face to the face region of the original, unchanged PNG. */
public final class MiguelArmorRenderer implements ArmorRenderer {
    private static final Identifier TEXTURE = Identifier.of("ovigia", "textures/entity/miguel.png");
    public static void initialize() {
        ArmorRenderer.register(new MiguelArmorRenderer(), MiguelEquipment.HELMET, MiguelEquipment.CHESTPLATE,
            MiguelEquipment.LEGGINGS, MiguelEquipment.BOOTS);
    }
    @Override public void render(MatrixStack matrices, VertexConsumerProvider consumers, ItemStack stack,
        LivingEntity entity, EquipmentSlot slot, int light, BipedEntityModel<LivingEntity> model) {
        var vertices = ItemRenderer.getArmorGlintConsumer(consumers, RenderLayer.getEntityCutoutNoCull(TEXTURE), stack.hasGlint());
        matrices.push();
        // Match vanilla biped baby head/body scaling, including animated part pivots.
        if (model.child) {
            if (slot == EquipmentSlot.HEAD) { matrices.scale(0.75F,0.75F,0.75F); matrices.translate(0,1,0); }
            else { matrices.scale(0.5F,0.5F,0.5F); matrices.translate(0,1.5F,0); }
        }
        switch (slot) {
            case HEAD -> box(matrices, vertices, model.head, light, -4.8F,-8.8F,-4.8F,4.8F,0.8F,4.8F);
            case CHEST -> {
                box(matrices, vertices, model.body, light,-4.8F,-0.8F,-2.8F,4.8F,12.8F,2.8F);
                box(matrices, vertices, model.rightArm, light,-3.8F,-2.8F,-2.8F,1.8F,8.8F,2.8F);
                box(matrices, vertices, model.leftArm, light,-1.8F,-2.8F,-2.8F,3.8F,8.8F,2.8F);
            }
            case LEGS -> {
                box(matrices, vertices, model.body, light,-4.45F,8,-2.45F,4.45F,12.45F,2.45F);
                box(matrices, vertices, model.rightLeg, light,-2.45F,-0.45F,-2.45F,2.45F,12.45F,2.45F);
                box(matrices, vertices, model.leftLeg, light,-2.45F,-0.45F,-2.45F,2.45F,12.45F,2.45F);
            }
            case FEET -> {
                box(matrices, vertices, model.rightLeg, light,-2.8F,6,-2.8F,2.8F,12.8F,2.8F);
                box(matrices, vertices, model.leftLeg, light,-2.8F,6,-2.8F,2.8F,12.8F,2.8F);
            }
            default -> { }
        }
        matrices.pop();
    }
    private static void box(MatrixStack matrices, VertexConsumer vertices, ModelPart part, int light,
        float x0,float y0,float z0,float x1,float y1,float z1) {
        if (!part.visible) return;
        matrices.push(); part.rotate(matrices);
        var m = matrices.peek();
        quad(vertices,m,light,0,0,-1,new float[][]{{x1,y0,z0},{x0,y0,z0},{x0,y1,z0},{x1,y1,z0}});
        quad(vertices,m,light,0,0,1,new float[][]{{x0,y0,z1},{x1,y0,z1},{x1,y1,z1},{x0,y1,z1}});
        quad(vertices,m,light,-1,0,0,new float[][]{{x0,y0,z0},{x0,y0,z1},{x0,y1,z1},{x0,y1,z0}});
        quad(vertices,m,light,1,0,0,new float[][]{{x1,y0,z1},{x1,y0,z0},{x1,y1,z0},{x1,y1,z1}});
        quad(vertices,m,light,0,-1,0,new float[][]{{x0,y0,z0},{x1,y0,z0},{x1,y0,z1},{x0,y0,z1}});
        quad(vertices,m,light,0,1,0,new float[][]{{x0,y1,z1},{x1,y1,z1},{x1,y1,z0},{x0,y1,z0}});
        matrices.pop();
    }
    private static void quad(VertexConsumer v, MatrixStack.Entry m, int light, float nx,float ny,float nz,float[][] p) {
        float[][] uv = {{.445F,.115F},{.625F,.115F},{.625F,.445F},{.445F,.445F}};
        for(int i=0;i<4;i++) v.vertex(m,p[i][0]/16,p[i][1]/16,p[i][2]/16)
            .color(255,255,255,255).texture(uv[i][0],uv[i][1]).overlay(OverlayTexture.DEFAULT_UV)
            .light(light).normal(m,nx,ny,nz);
    }
}
