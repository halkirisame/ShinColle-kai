package com.lulan.shincolle.client.particle;

import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Values;
import com.lulan.shincolle.utility.CalcHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * SPARKLE PARTICLE
 * Light quad sparkle effects around a point.
 * <p>
 * type:
 * 0: red random
 * 1: blue eye fire particle
 * 2: green random
 * 3: blue random
 * 4: RG random
 * 5: RB random
 * 6: GB random
 * 7: RGB random
 * 8: R only
 * 9: G only
 * 10: B only
 */
@OnlyIn(Dist.CLIENT)
public class ParticleSparkle extends Particle {

    private int numBeam = 30;
    private final int particleType;
    private final Entity host;
    private float particleScale;
    private int beamCurrent;
    private float[][] beamPos; // beam position: 0~2: xyz, 3~6:RGBA, 7:age
    private float beamFad, beamSpd, beamThick, beamHeight;

    public ParticleSparkle(Entity entity, int type, float... parms) {
        super((ClientLevel) entity.level(), 0F, 0F, 0F);
        this.setBoundingBox(this.getBoundingBox().inflate(0));
        this.host = entity;
        this.xd = 0D;
        this.zd = 0D;
        this.yd = 0D;
        this.particleType = type;
        this.hasPhysics = false;
        this.beamCurrent = 0; // new beam index

        int particleSetting = Minecraft.getInstance().options.particles().get().getId();

        switch (type) {

            case 0:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 9:
            case 10:
                this.particleScale = parms[0];
                this.beamFad = parms[1];
                this.beamSpd = parms[2];
                this.beamThick = parms[3];
                this.rCol = parms[4];
                this.gCol = parms[5];
                this.bCol = parms[6];
                this.alpha = parms[7];
                this.beamHeight = parms[8];
                this.lifetime = 20;
                numBeam = (3 - particleSetting) * 15;
                this.beamPos = new float[numBeam][8];
                this.setPos(entity.getX(), entity.getY() + this.beamHeight, entity.getZ());
                break;
            case 8:
                this.particleScale = parms[0];
                this.beamFad = parms[1];
                this.beamSpd = parms[2];
                this.beamThick = parms[3];
                this.rCol = parms[4];
                this.gCol = parms[5];
                this.bCol = parms[6];
                this.alpha = parms[7];
                this.beamHeight = parms[8];
                this.lifetime = 120;
                numBeam = (3 - particleSetting) * 30;
                this.beamPos = new float[numBeam][8];
                this.setPos(entity.getX(), entity.getY() + this.beamHeight, entity.getZ());
                break;

            case 1:
                this.particleScale = 0.018F;
                this.beamHeight = parms[0];
                this.beamFad = parms[1];
                this.beamSpd = parms[2];
                this.rCol = parms[3];
                this.gCol = parms[4];
                this.bCol = parms[5];
                this.alpha = parms[6];
                this.lifetime = 50;
                numBeam = (3 - particleSetting) * 15;
                this.beamPos = new float[numBeam][11];
                this.setPos(entity.getX(), entity.getY() + this.beamHeight, entity.getZ());
                break;
        }

        // init pos
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        Vec3 camPos = camera.getPosition();
        float x = (float) (Mth.lerp(partialTick, this.xo, this.x) - camPos.x());
        float y = (float) (Mth.lerp(partialTick, this.yo, this.y) - camPos.y());
        float z = (float) (Mth.lerp(partialTick, this.zo, this.z) - camPos.z());

        // compute billboard vectors from camera
        float yaw = camera.getYRot() * Mth.DEG_TO_RAD;
        float pitch = camera.getXRot() * Mth.DEG_TO_RAD;
        float cosYaw = Mth.cos(yaw);
        float sinYaw = Mth.sin(yaw);
        float cosPitch = Mth.cos(pitch);
        float sinPitch = Mth.sin(pitch);
        float sinYawsinPitch = sinYaw * sinPitch;
        float cosYawsinPitch = cosYaw * sinPitch;

        float cosYawScale = cosYaw * this.particleScale;
        float sinYawScale = sinYaw * this.particleScale;
        float cosPitchScale = cosPitch * this.particleScale;
        float sinYawSinPitchScale = sinYawsinPitch * this.particleScale;
        float cosYawSinPitchScale = cosYawsinPitch * this.particleScale;

        double v0x = -cosYawScale - sinYawSinPitchScale;
        double v0y = -cosPitchScale;
        double v0z = -sinYawScale - cosYawSinPitchScale;
        double v1x = -cosYawScale + sinYawSinPitchScale;
        double v1y = cosPitchScale;
        double v1z = -sinYawScale + cosYawSinPitchScale;
        double v2x = cosYawScale + sinYawSinPitchScale;
        double v2y = cosPitchScale;
        double v2z = sinYawScale + cosYawSinPitchScale;
        double v3x = cosYawScale - sinYawSinPitchScale;
        double v3y = -cosPitchScale;
        double v3z = sinYawScale - cosYawSinPitchScale;

        try {
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();

            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder builder = tesselator.getBuilder();
            builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            for (float[] beam : this.beamPos) {
                if (beam[3] == 0F || beam[4] == 0F || beam[5] == 0F || beam[6] == 0F)
                    continue;
                float size = (20F - beam[7]) * 0.05F;
                double bx = (double) x + beam[0];
                double by = (double) y + beam[1];
                double bz = (double) z + beam[2];
                float r = beam[3];
                float g = beam[4];
                float b = beam[5];
                float a = beam[6];

                builder.vertex(bx + v0x * size, by + v0y * size, bz + v0z * size).color(r, g, b, a).endVertex();
                builder.vertex(bx + v1x * size, by + v1y * size, bz + v1z * size).color(r, g, b, a).endVertex();
                builder.vertex(bx + v2x * size, by + v2y * size, bz + v2z * size).color(r, g, b, a).endVertex();
                builder.vertex(bx + v3x * size, by + v3y * size, bz + v3z * size).color(r, g, b, a).endVertex();
            }

            tesselator.end();
        } finally {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    /**
     * Called to update the entity's position/logic.
     */
    @Override
    public void tick() {
        // update age
        if (this.age++ > this.lifetime || this.host == null) {
            this.remove();
            return;
        }

        // update movement
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        int particleSetting = Minecraft.getInstance().options.particles().get().getId();

        // update beam
        switch (this.particleType) {

            case 0: // light sparkle around point
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10: {
                float red = 1F;
                float green = 1F;
                float blue = 1F;

                for (int i = 0; i < (4 - particleSetting); i++) {
                    // random color
                    switch (this.particleType) {
                        case 0:
                            red += this.random.nextFloat() * 1.2F - 0.5F;
                            break;
                        case 2:
                            green += this.random.nextFloat() * 1.2F - 0.3F;
                            break;
                        case 3:
                            blue += this.random.nextFloat() * 1.2F - 0.5F;
                            break;
                        case 4:
                            red += this.random.nextFloat() * 1.2F - 0.5F;
                            green += this.random.nextFloat() * 1.2F - 0.5F;
                            break;
                        case 5:
                            red += this.random.nextFloat() * 1.2F - 0.5F;
                            blue += this.random.nextFloat() * 1.2F - 0.5F;
                            break;
                        case 6:
                            green += this.random.nextFloat() * 1.2F - 0.5F;
                            blue += this.random.nextFloat() * 1.2F - 0.5F;
                            break;
                        case 7:
                            red += this.random.nextFloat() * 1.2F - 0.5F;
                            green += this.random.nextFloat() * 1.2F - 0.5F;
                            blue += this.random.nextFloat() * 1.2F - 0.5F;
                            break;
                        case 8:
                            red += this.random.nextFloat() * 1.2F - 0.5F;
                            green = 0.001F;
                            blue = 0.001F;
                            break;
                        case 9:
                            red = 0.001F;
                            green += this.random.nextFloat() * 1.2F - 0.5F;
                            blue = 0.001F;
                            break;
                        case 10:
                            red = 0.001F;
                            green = 0.001F;
                            blue += this.random.nextFloat() * 1.2F - 0.5F;
                            break;
                    }

                    // create new beam
                    float[] slot = this.beamPos[this.beamCurrent];
                    slot[0] = (float) (this.host.getX() - this.x) + (this.random.nextFloat() - 0.5F) * this.beamFad;
                    slot[1] = (float) (this.host.getY() - this.y) + this.beamHeight
                            + (this.random.nextFloat() - 0.5F) * this.beamFad;
                    slot[2] = (float) (this.host.getZ() - this.z) + (this.random.nextFloat() - 0.5F) * this.beamFad;
                    slot[3] = red;
                    slot[4] = green;
                    slot[5] = blue;
                    slot[6] = this.alpha;
                    slot[7] = 0F;
                    this.beamCurrent++;
                    if (this.beamCurrent >= this.beamPos.length)
                        this.beamCurrent = 0;
                }

                // update beam pos: halve dist to (0,0,0)
                for (int i = 0; i < this.beamPos.length; i++) {
                    // move
                    this.beamPos[i][0] += this.rCol;
                    this.beamPos[i][1] += this.gCol;
                    this.beamPos[i][2] += this.bCol;

                    // age++
                    this.beamPos[i][7] += 1F;

                    // alpha random
                    this.beamPos[i][6] = this.random.nextFloat() + 0.1F;
                    if (this.beamPos[i][6] > 1F)
                        this.beamPos[i][6] = 1F;
                }
            }
            break;
            case 1: // blue eye fire
            {
                // update pos
                this.setPos(this.host.getX(), this.host.getY() + this.beamHeight, this.host.getZ());

                float eyex = ((IShipEmotion) this.host).getStateFlag(ID.F.HeadTilt) ? this.beamFad - 0.05F
                        : this.beamFad;
                float eyeh = ((IShipEmotion) this.host).getStateFlag(ID.F.HeadTilt) ? 0.02F : 0F;
                float[] headpos = CalcHelper.rotateXYZByYawPitch(eyex, 0.19F + eyeh, this.beamSpd,
                        this.host.getYHeadRot() * Values.N.DIV_PI_180,
                        this.host.getXRot() * Values.N.DIV_PI_180, 1F);
                float[] headmov = CalcHelper.rotateXZByAxis(1F, 1F,
                        this.host.getYHeadRot() * Values.N.DIV_PI_180, 0.025F);

                for (int i = 0; i < (4 - particleSetting); i++) {
                    // create new beam
                    float[] slot = this.beamPos[this.beamCurrent];
                    slot[0] = headpos[0] + (this.random.nextFloat() - 0.5F) * 0.1F; // xyz pos
                    slot[1] = headpos[1] + (this.random.nextFloat() - 0.5F) * 0.1F;
                    slot[2] = headpos[2] + (this.random.nextFloat() - 0.5F) * 0.1F;
                    slot[3] = this.rCol + this.random.nextFloat() + 0.4F; // rgba
                    slot[4] = this.gCol;
                    slot[5] = this.bCol;
                    slot[6] = this.alpha;
                    slot[7] = 0F; // age
                    slot[8] = headmov[1];
                    slot[9] = 0.01F;
                    slot[10] = headmov[0]; // motion
                    this.beamCurrent++;
                    if (this.beamCurrent >= this.beamPos.length)
                        this.beamCurrent = 0;
                }

                // update beam pos: halve dist to (0,0,0)
                for (int i = 0; i < this.beamPos.length; i++) {
                    // move
                    this.beamPos[i][8] *= 0.99F;
                    this.beamPos[i][9] *= 1.08F;
                    this.beamPos[i][10] *= 0.99F;
                    this.beamPos[i][0] += this.beamPos[i][8];
                    this.beamPos[i][1] += this.beamPos[i][9];
                    this.beamPos[i][2] += this.beamPos[i][10];

                    // age++
                    this.beamPos[i][7] += 1F;

                    // alpha random
                    this.beamPos[i][6] *= 0.92F;
                    if (this.beamPos[i][6] > 1F)
                        this.beamPos[i][6] = 1F;
                }
            }
            break;
        }

    }

}
