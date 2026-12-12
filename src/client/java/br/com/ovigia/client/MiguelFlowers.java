package br.com.ovigia.client;

import br.com.ovigia.MiguelRealm;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.*;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.ChunkStatus;

/** Dimension-local flower decorations; never replaces a block or a global vanilla texture. */
public final class MiguelFlowers {
    private static final Identifier TEXTURE = Identifier.of("ovigia", "textures/entity/miguel.png");
    private static final int RADIUS = 48;
    private static final Map<Long, List<BlockPos>> FLOWERS = new HashMap<>();
    private static ClientWorld world;
    private static int cursor, centerX, centerZ, centerY;
    private MiguelFlowers() {}
    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(MiguelFlowers::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(MiguelFlowers::render);
    }
    private static boolean flower(BlockState state) {
        if (state.getBlock() instanceof FlowerPotBlock pot) return flower(pot.getContent().getDefaultState());
        // Leaves remain foliage; the flower tag also includes entire cherry/azalea leaf blocks.
        return state.isIn(BlockTags.FLOWERS) && !(state.getBlock() instanceof LeavesBlock)
            && !(state.contains(Properties.DOUBLE_BLOCK_HALF) && state.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER);
    }
    private static void tick(MinecraftClient client) {
        if (client.world != world) { FLOWERS.clear(); cursor=0; world=client.world; }
        if (world == null || client.player == null || !world.getRegistryKey().equals(MiguelRealm.WORLD)) {
            FLOWERS.clear(); return;
        }
        if (client.isPaused()) return;
        var camera = client.getCameraEntity();
        if (camera == null) return;
        int cx=camera.getBlockX() >> 4, cz=camera.getBlockZ() >> 4, cy=camera.getBlockY();
        if (cx != centerX || cz != centerZ || Math.abs(cy-centerY) >= 16) {
            centerX=cx; centerZ=cz; centerY=cy; cursor=0;
            FLOWERS.keySet().removeIf(key -> Math.abs(ChunkPos.getPackedX(key)-cx)>3 || Math.abs(ChunkPos.getPackedZ(key)-cz)>3);
        }
        // Four loaded chunks per tick, palette checks skip sections with no flowers.
        // A stationary 7x7 area refreshes in at most 13 ticks; nothing is force-loaded.
        for (int budget=0; budget<4; budget++) {
            int x=cx+cursor%7-3, z=cz+cursor/7-3;
            cursor=(cursor+1)%49;
            long key=ChunkPos.toLong(x,z);
            var chunk=world.getChunkManager().getChunk(x,z,ChunkStatus.FULL,false);
            if (chunk == null) { FLOWERS.remove(key); continue; }
            var positions=new ArrayList<BlockPos>();
            var sections=chunk.getSectionArray();
            for (int section=0; section<sections.length; section++) {
                int bottom=world.getBottomY()+section*16;
                if (bottom > cy+RADIUS || bottom+15 < cy-RADIUS || sections[section].isEmpty()
                    || !sections[section].hasAny(MiguelFlowers::flower)) continue;
                for (int by=0; by<16; by++) for (int bz=0; bz<16; bz++) for (int bx=0; bx<16; bx++)
                    if (flower(sections[section].getBlockState(bx,by,bz)))
                        positions.add(new BlockPos(x*16+bx,bottom+by,z*16+bz));
            }
            if (positions.isEmpty()) FLOWERS.remove(key); else FLOWERS.put(key,positions);
        }
    }
    private static void render(WorldRenderContext context) {
        if (context.world()!=world || !context.world().getRegistryKey().equals(MiguelRealm.WORLD)
            || context.consumers()==null || context.matrixStack()==null) return;
        var matrices=context.matrixStack();
        var vertices=context.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        var camera=context.camera();
        var eye=camera.getPos();
        for (var positions:FLOWERS.values()) for (var pos:positions) {
            if (pos.getSquaredDistance(eye)>RADIUS*RADIUS || !world.isChunkLoaded(pos.getX()>>4,pos.getZ()>>4)) continue;
            if (context.frustum()!=null && !context.frustum().isVisible(new Box(pos).expand(.3))) continue;
            var state=world.getBlockState(pos);
            if (!flower(state)) continue; // Broken/replaced flowers disappear immediately.
            boolean pot=state.getBlock() instanceof FlowerPotBlock;
            boolean petals=state.isOf(Blocks.PINK_PETALS);
            boolean tall=state.isIn(BlockTags.TALL_FLOWERS);
            var offset=state.getModelOffset(world,pos);
            float size=petals?.18F:pot?.28F:tall?.48F:.34F;
            double height=petals?.12:pot?.68:state.isOf(Blocks.SPORE_BLOSSOM)?.65:tall?.6:.56;
            int count=petals?state.get(Properties.FLOWER_AMOUNT):1;
            int light=WorldRenderer.getLightmapCoordinates(world,pos);
            for (int i=0;i<count;i++) {
                double dx=petals?(i%2==0?-.22:.22):0, dz=petals?(i<2?-.22:.22):0;
                Vec3d anchor=Vec3d.ofBottomCenter(pos).add(offset).add(dx,height,dz);
                // A small offset toward the viewer keeps the face ahead of the crossed flower planes.
                anchor=anchor.add(eye.subtract(anchor).normalize().multiply(petals?.02:.12)).subtract(eye);
                matrices.push(); matrices.translate(anchor.x,anchor.y,anchor.z); matrices.multiply(camera.getRotation());
                var m=matrices.peek();
                vertex(vertices,m,-size/2,-size/2,.445F,.445F,light);
                vertex(vertices,m,size/2,-size/2,.625F,.445F,light);
                vertex(vertices,m,size/2,size/2,.625F,.115F,light);
                vertex(vertices,m,-size/2,size/2,.445F,.115F,light);
                matrices.pop();
            }
        }
    }
    private static void vertex(VertexConsumer v, net.minecraft.client.util.math.MatrixStack.Entry m,
        float x,float y,float u,float vv,int light) {
        v.vertex(m,x,y,0).color(255,255,255,255).texture(u,vv).overlay(OverlayTexture.DEFAULT_UV)
            .light(light).normal(m,0,0,1);
    }
}
