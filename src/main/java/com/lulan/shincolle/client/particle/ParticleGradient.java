package com.lulan.shincolle.client.particle;

import com.lulan.shincolle.reference.Reference;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * GRADIENT WAVE RING PARTICLE
 * <p>
 * type 0: gradient radiate IN
 * type 1: gradient radiate OUT
 * type 2: gradient radiate OUT and posY updated with host
 */
@OnlyIn(Dist.CLIENT)
public class ParticleGradient extends Particle {

    private static final ResourceLocation TEXTURE = new ResourceLocation(Reference.MOD_ID,
            "textures/particles/particlegradient.png");
    private final int particleType;
    private final Entity host;
    private int gradCurrent;
    private int gradSpace;
    private float[][] gradPos; // grad position: 0: rad, 1: prev rad, 2~5:RGBA, 6:age
    private float gradRad, gradSpd, gradFad, gradHFad, gradSlope;
    private float pScale;

    public ParticleGradient(ClientLevel level, Entity entity, int type, float... parms) {
        super(level, 0F, 0F, 0F);
        this.setBoundingBox(this.getBoundingBox().inflate(0));
        this.host = entity;
        this.xd = 0D;
        this.zd = 0D;
        this.yd = 0D;
        this.particleType = type;
        this.hasPhysics = false;
        this.gradCurrent = 0; // new grad index

        switch (type) {
            case 0:
            case 1:
                this.pScale = parms[0];
                this.gradRad = 0F;
                this.gradFad = parms[1];
                this.gradSpd = parms[2];
                this.gradHFad = 20F;
                this.gradSlope = 1.5F;
                this.gradSpace = (int) parms[3];
                if (this.gradSpace <= 1)
                    this.gradSpace = 1;
                this.rCol = parms[4];
                this.gCol = parms[5];
                this.bCol = parms[6];
                this.alpha = parms[7];
                this.lifetime = 80;
                this.gradPos = new float[20][7];
                this.setPos(entity.getX(), entity.getY(), entity.getZ());
                break;
            case 2:
                this.pScale = parms[0];
                this.gradRad = 0F;
                this.gradFad = parms[1];
                this.gradSpd = parms[2];
                this.gradSpace = (int) parms[3];
                if (this.gradSpace <= 1)
                    this.gradSpace = 1;
                this.rCol = parms[4];
                this.gCol = parms[5];
                this.bCol = parms[6];
                this.alpha = parms[7];
                this.gradHFad = parms[8];
                this.gradSlope = parms[9];
                this.lifetime = 80;
                this.gradPos = new float[20][7];
                this.setPos(entity.getX(), entity.getY(), entity.getZ());
                break;
        }

        // init pos
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        try {
            RenderSystem.setShaderTexture(0, TEXTURE);
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();

            Vec3 camPos = camera.getPosition();
            float px = (float) (Mth.lerp(partialTick, this.xo, this.x) - camPos.x());
            float py = (float) (Mth.lerp(partialTick, this.yo, this.y) - camPos.y());
            float pz = (float) (Mth.lerp(partialTick, this.zo, this.z) - camPos.z());

            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder builder = tesselator.getBuilder();
            boolean began = false;

            for (float[] grad : this.gradPos) {
                // too far away or too transparent, skip
                if (grad[5] < 0.05F)
                    continue;

                if (!began) {
                    builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
                    began = true;
                }

                float rad = grad[1] + (grad[0] - grad[1]) * partialTick;
                float h = (this.gradHFad - grad[6]) / this.gradHFad;
                if (h < 0.1F)
                    h = 0.1F;

                float r = grad[2];
                float g = grad[3];
                float b = grad[4];
                float a = grad[5];

                float topRad = rad * this.gradSlope;
                double bXp = px + rad;
                double bXn = px - rad;
                double bZp = pz + rad;
                double bZn = pz - rad;
                double bY = py;
                double tXp = px + topRad;
                double tXn = px - topRad;
                double tZp = pz + topRad;
                double tZn = pz - topRad;
                double tY = py + this.pScale * h;

                // Front face: 4 quads around the ring (+x,+z) -> (-x,+z) -> (-x,-z) -> (+x,-z) -> (+x,+z)
                emitRingQuad(builder, bXp, bY, bZp, tXp, tY, tZp, 0F, bXn, bZp, tXn, tZp, 1F, r, g, b, a);
                emitRingQuad(builder, bXn, bY, bZp, tXn, tY, tZp, 1F, bXn, bZn, tXn, tZn, 0F, r, g, b, a);
                emitRingQuad(builder, bXn, bY, bZn, tXn, tY, tZn, 0F, bXp, bZn, tXp, tZn, 1F, r, g, b, a);
                emitRingQuad(builder, bXp, bY, bZn, tXp, tY, tZn, 1F, bXp, bZp, tXp, tZp, 0F, r, g, b, a);

                // Back face (reversed winding): (+x,+z) -> (+x,-z) -> (-x,-z) -> (-x,+z) -> (+x,+z)
                emitRingQuad(builder, bXp, bY, bZp, tXp, tY, tZp, 0F, bXp, bZn, tXp, tZn, 1F, r, g, b, a);
                emitRingQuad(builder, bXp, bY, bZn, tXp, tY, tZn, 1F, bXn, bZn, tXn, tZn, 0F, r, g, b, a);
                emitRingQuad(builder, bXn, bY, bZn, tXn, tY, tZn, 0F, bXn, bZp, tXn, tZp, 1F, r, g, b, a);
                emitRingQuad(builder, bXn, bY, bZp, tXn, tY, tZp, 1F, bXp, bZp, tXp, tZp, 0F, r, g, b, a);
            }

            if (began) {
                tesselator.end();
            }
        } finally {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }

    private static void emitRingQuad(
            BufferBuilder builder,
            double bX0, double bY, double bZ0,
            double tX0, double tY, double tZ0, float u0,
            double bX1, double bZ1,
            double tX1, double tZ1, float u1,
            float r, float g, float b, float a) {
        builder.vertex(bX0, bY, bZ0).uv(u0, 1F).color(r, g, b, a).endVertex();
        builder.vertex(tX0, tY, tZ0).uv(u0, 0F).color(r, g, b, a).endVertex();
        builder.vertex(tX1, tY, tZ1).uv(u1, 0F).color(r, g, b, a).endVertex();
        builder.vertex(bX1, bY, bZ1).uv(u1, 1F).color(r, g, b, a).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    @Override
    public void tick() {
        // update age
        if (this.age++ > this.lifetime) {
            this.remove();
            return;
        }

        // update movement
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        // update grad
        switch (this.particleType) {
            case 0: // IN
                break;
            case 1: // OUT
            {
                if (this.host != null) {
                    this.setPos(this.host.getX(), this.host.getY(), this.host.getZ());
                }

                if (this.age <= 40 && this.age % this.gradSpace == 0) {
                    float[] slot = this.gradPos[this.gradCurrent];
                    slot[0] = 0F;
                    slot[1] = 0F;
                    slot[2] = this.rCol;
                    slot[3] = this.gCol;
                    slot[4] = this.bCol;
                    slot[5] = this.alpha;
                    slot[6] = 0F;
                    this.gradCurrent++;
                    if (this.gradCurrent >= this.gradPos.length)
                        this.gradCurrent = 0;
                }

                for (int i = 0; i < this.gradPos.length; i++) {
                    // move
                    this.gradPos[i][1] = this.gradPos[i][0]; // prev rad for interpolation
                    this.gradPos[i][0] += this.gradSpd;

                    // age++
                    this.gradPos[i][6] += 1;

                    // alpha--
                    if (this.age % 2 == 0)
                        this.gradPos[i][5] *= this.gradFad;
                }
            }
            break;
            case 2: // OUT and update posY
            {
                if (this.age == 1) {
                    float[] slot = this.gradPos[0];
                    slot[0] = 0F;
                    slot[1] = 0F;
                    slot[2] = this.rCol;
                    slot[3] = this.gCol;
                    slot[4] = this.bCol;
                    slot[5] = this.alpha;
                    slot[6] = 0F;
                }

                // move
                this.gradPos[0][1] = this.gradPos[0][0]; // prev rad for interpolation
                this.gradPos[0][0] += this.gradSpd;

                // age++
                this.gradPos[0][6] += 1;

                // alpha--
                if ((this.age & 1) == 0)
                    this.gradPos[0][5] *= this.gradFad;
            }
            break;
        }

    }

}
