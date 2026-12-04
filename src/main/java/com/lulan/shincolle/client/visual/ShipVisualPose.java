package com.lulan.shincolle.client.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Samples the actual animated support geometry using the same transforms as GeckoLib. */
final class ShipVisualPose {
    private static final float INV_16 = 1.0F / 16.0F;
    private static final String[] LEG_ROLES = {"leg_left", "leg_right"};

    private ShipVisualPose() { }

    static float minimumSupportY(BakedGeoModel model, Map<String, String> rig) {
        return SupportSampler.compile(model, rig).minimumSupportY();
    }

    /**
     * Pre-compiled zero-allocation support sampler for a {@link BakedGeoModel}.
     * Pre-bakes static cube-local transforms into deduplicated bone-local corner coordinates,
     * caches per-bone 3x3 rotation matrices when angles are unchanged, and evaluates only the Y
     * coordinate of each animated corner using a flat affine stack.
     */
    static final class SupportSampler {
        static final SupportSampler EMPTY = new SupportSampler(
                new GeoBone[0], new int[0], new boolean[0], new int[0], new int[0], new float[0]);

        private final GeoBone[] bones;
        private final int[] parentIdx;
        private final boolean[] hasChildren;
        private final int[] pointStart;
        private final int[] pointEnd;
        private final float[] points;
        private final float[] matrices;
        private final float[] lastRx;
        private final float[] lastRy;
        private final float[] lastRz;
        private final float[] cachedRot;

        private SupportSampler(GeoBone[] bones, int[] parentIdx, boolean[] hasChildren,
                               int[] pointStart, int[] pointEnd, float[] points) {
            this.bones = bones;
            this.parentIdx = parentIdx;
            this.hasChildren = hasChildren;
            this.pointStart = pointStart;
            this.pointEnd = pointEnd;
            this.points = points;
            int n = bones.length;
            this.matrices = new float[n * 12];
            this.lastRx = new float[n];
            this.lastRy = new float[n];
            this.lastRz = new float[n];
            Arrays.fill(this.lastRx, Float.NaN);
            this.cachedRot = new float[n * 9];
        }

        static SupportSampler compile(BakedGeoModel model, Map<String, String> rig) {
            List<GeoBone> order = new ArrayList<>(16);
            IdentityHashMap<GeoBone, Integer> indexByBone = new IdentityHashMap<>();
            List<Integer> parentIndices = new ArrayList<>(16);
            List<float[]> bonePoints = new ArrayList<>(16);

            PoseStack cubeStack = new PoseStack();
            Vector3f tmp = new Vector3f();

            for (String role : LEG_ROLES) {
                String name = rig.get(role);
                GeoBone leg = name == null ? null : model.getBone(name).orElse(null);
                if (leg == null) {
                    continue;
                }
                int parentIdx = ensureAncestors(leg.getParent(), order, indexByBone, parentIndices, bonePoints);
                collectSubtree(leg, parentIdx, order, indexByBone, parentIndices, bonePoints, cubeStack, tmp);
            }

            int n = order.size();
            if (n == 0) {
                return EMPTY;
            }
            GeoBone[] bones = order.toArray(new GeoBone[0]);
            int[] pIdx = new int[n];
            boolean[] hasChild = new boolean[n];
            int[] pStart = new int[n];
            int[] pEnd = new int[n];
            int totalFloats = 0;
            for (int i = 0; i < n; i++) {
                int p = parentIndices.get(i);
                pIdx[i] = p;
                if (p >= 0) {
                    hasChild[p] = true;
                }
                totalFloats += bonePoints.get(i).length;
            }
            float[] pts = new float[totalFloats];
            int cursor = 0;
            for (int i = 0; i < n; i++) {
                float[] bp = bonePoints.get(i);
                pStart[i] = cursor;
                if (bp.length > 0) {
                    System.arraycopy(bp, 0, pts, cursor, bp.length);
                    cursor += bp.length;
                }
                pEnd[i] = cursor;
            }
            return new SupportSampler(bones, pIdx, hasChild, pStart, pEnd, pts);
        }

        private static int ensureAncestors(GeoBone bone, List<GeoBone> order,
                                           IdentityHashMap<GeoBone, Integer> indexByBone,
                                           List<Integer> parentIndices, List<float[]> bonePoints) {
            if (bone == null) {
                return -1;
            }
            Integer existing = indexByBone.get(bone);
            if (existing != null) {
                return existing;
            }
            int pIdx = ensureAncestors(bone.getParent(), order, indexByBone, parentIndices, bonePoints);
            int idx = order.size();
            order.add(bone);
            indexByBone.put(bone, idx);
            parentIndices.add(pIdx);
            bonePoints.add(new float[0]);
            return idx;
        }

        private static void collectSubtree(GeoBone bone, int parentIdx, List<GeoBone> order,
                                           IdentityHashMap<GeoBone, Integer> indexByBone,
                                           List<Integer> parentIndices, List<float[]> bonePoints,
                                           PoseStack cubeStack, Vector3f tmp) {
            Integer existing = indexByBone.get(bone);
            int idx;
            if (existing != null) {
                idx = existing;
                if (bonePoints.get(idx).length == 0) {
                    bonePoints.set(idx, bakeBoneLocalPoints(bone, cubeStack, tmp));
                }
            } else {
                idx = order.size();
                order.add(bone);
                indexByBone.put(bone, idx);
                parentIndices.add(parentIdx);
                bonePoints.add(bakeBoneLocalPoints(bone, cubeStack, tmp));
            }
            for (GeoBone child : bone.getChildBones()) {
                collectSubtree(child, idx, order, indexByBone, parentIndices, bonePoints, cubeStack, tmp);
            }
        }

        private static float[] bakeBoneLocalPoints(GeoBone bone, PoseStack cubeStack, Vector3f tmp) {
            var cubes = bone.getCubes();
            if (cubes.isEmpty()) {
                return new float[0];
            }
            Set<PointKey> seen = new HashSet<>(cubes.size() * 12);
            float[] buf = new float[cubes.size() * 24];
            int count = 0;
            for (var cube : cubes) {
                cubeStack.pushPose();
                RenderUtils.translateToPivotPoint(cubeStack, cube);
                RenderUtils.rotateMatrixAroundCube(cubeStack, cube);
                RenderUtils.translateAwayFromPivotPoint(cubeStack, cube);
                Matrix4f mat = cubeStack.last().pose();
                for (var quad : cube.quads()) {
                    if (quad == null) {
                        continue;
                    }
                    for (var vertex : quad.vertices()) {
                        mat.transformPosition(vertex.position(), tmp);
                        PointKey key = new PointKey(
                                Float.floatToIntBits(tmp.x),
                                Float.floatToIntBits(tmp.y),
                                Float.floatToIntBits(tmp.z));
                        if (seen.add(key)) {
                            if (count + 3 > buf.length) {
                                buf = Arrays.copyOf(buf, buf.length * 2);
                            }
                            buf[count] = tmp.x;
                            buf[count + 1] = tmp.y;
                            buf[count + 2] = tmp.z;
                            count += 3;
                        }
                    }
                }
                cubeStack.popPose();
            }
            return count == buf.length ? buf : Arrays.copyOf(buf, count);
        }

        float minimumSupportY() {
            GeoBone[] bones = this.bones;
            int n = bones.length;
            if (n == 0) {
                return Float.POSITIVE_INFINITY;
            }
            int[] parentIdx = this.parentIdx;
            boolean[] hasChildren = this.hasChildren;
            int[] pointStart = this.pointStart;
            int[] pointEnd = this.pointEnd;
            float[] points = this.points;
            float[] matrices = this.matrices;
            float[] lastRx = this.lastRx;
            float[] lastRy = this.lastRy;
            float[] lastRz = this.lastRz;
            float[] cachedRot = this.cachedRot;
            float minimum = Float.POSITIVE_INFINITY;

            for (int i = 0; i < n; i++) {
                GeoBone bone = bones[i];
                int p = parentIdx[i];
                float m00;
                float m01;
                float m02;
                float m10;
                float m11;
                float m12;
                float m20;
                float m21;
                float m22;
                float m30;
                float m31;
                float m32;
                if (p < 0) {
                    m00 = 1.0F;
                    m01 = 0.0F;
                    m02 = 0.0F;
                    m10 = 0.0F;
                    m11 = 1.0F;
                    m12 = 0.0F;
                    m20 = 0.0F;
                    m21 = 0.0F;
                    m22 = 1.0F;
                    m30 = 0.0F;
                    m31 = 0.0F;
                    m32 = 0.0F;
                } else {
                    int pb = p * 12;
                    m00 = matrices[pb];
                    m01 = matrices[pb + 1];
                    m02 = matrices[pb + 2];
                    m10 = matrices[pb + 3];
                    m11 = matrices[pb + 4];
                    m12 = matrices[pb + 5];
                    m20 = matrices[pb + 6];
                    m21 = matrices[pb + 7];
                    m22 = matrices[pb + 8];
                    m30 = matrices[pb + 9];
                    m31 = matrices[pb + 10];
                    m32 = matrices[pb + 11];
                }

                // 1+2. translateMatrixToBone(-posX/16, posY/16, posZ/16) + translateToPivotPoint(pivot/16)
                float pivX = bone.getPivotX();
                float pivY = bone.getPivotY();
                float pivZ = bone.getPivotZ();
                float tx = (pivX - bone.getPosX()) * INV_16;
                float ty = (pivY + bone.getPosY()) * INV_16;
                float tz = (pivZ + bone.getPosZ()) * INV_16;
                if (tx != 0.0F || ty != 0.0F || tz != 0.0F) {
                    m30 += m00 * tx + m10 * ty + m20 * tz;
                    m31 += m01 * tx + m11 * ty + m21 * tz;
                    m32 += m02 * tx + m12 * ty + m22 * tz;
                }

                // 3. rotateMatrixAroundBone: Z, then Y, then X (cached 3x3)
                float rx = bone.getRotX();
                float ry = bone.getRotY();
                float rz = bone.getRotZ();
                if (rx != 0.0F || ry != 0.0F || rz != 0.0F) {
                    int rBase = i * 9;
                    if (rx != lastRx[i] || ry != lastRy[i] || rz != lastRz[i]) {
                        computeRotationZYX(rx, ry, rz, cachedRot, rBase);
                        lastRx[i] = rx;
                        lastRy[i] = ry;
                        lastRz[i] = rz;
                    }
                    float r00 = cachedRot[rBase];
                    float r01 = cachedRot[rBase + 1];
                    float r02 = cachedRot[rBase + 2];
                    float r10 = cachedRot[rBase + 3];
                    float r11 = cachedRot[rBase + 4];
                    float r12 = cachedRot[rBase + 5];
                    float r20 = cachedRot[rBase + 6];
                    float r21 = cachedRot[rBase + 7];
                    float r22 = cachedRot[rBase + 8];

                    float tm00 = m00 * r00 + m10 * r01 + m20 * r02;
                    float tm01 = m01 * r00 + m11 * r01 + m21 * r02;
                    float tm02 = m02 * r00 + m12 * r01 + m22 * r02;
                    float tm10 = m00 * r10 + m10 * r11 + m20 * r12;
                    float tm11 = m01 * r10 + m11 * r11 + m21 * r12;
                    float tm12 = m02 * r10 + m12 * r11 + m22 * r12;
                    m20 = m00 * r20 + m10 * r21 + m20 * r22;
                    m21 = m01 * r20 + m11 * r21 + m21 * r22;
                    m22 = m02 * r20 + m12 * r21 + m22 * r22;
                    m00 = tm00;
                    m01 = tm01;
                    m02 = tm02;
                    m10 = tm10;
                    m11 = tm11;
                    m12 = tm12;
                }

                // 4. scaleMatrixForBone
                float scx = bone.getScaleX();
                float scy = bone.getScaleY();
                float scz = bone.getScaleZ();
                if (scx != 1.0F || scy != 1.0F || scz != 1.0F) {
                    m00 *= scx;
                    m01 *= scx;
                    m02 *= scx;
                    m10 *= scy;
                    m11 *= scy;
                    m12 *= scy;
                    m20 *= scz;
                    m21 *= scz;
                    m22 *= scz;
                }

                // 5. translateAwayFromPivotPoint(-pivot/16)
                if (pivX != 0.0F || pivY != 0.0F || pivZ != 0.0F) {
                    float apx = -pivX * INV_16;
                    float apy = -pivY * INV_16;
                    float apz = -pivZ * INV_16;
                    m30 += m00 * apx + m10 * apy + m20 * apz;
                    m31 += m01 * apx + m11 * apy + m21 * apz;
                    m32 += m02 * apx + m12 * apy + m22 * apz;
                }

                if (hasChildren[i]) {
                    int b = i * 12;
                    matrices[b] = m00;
                    matrices[b + 1] = m01;
                    matrices[b + 2] = m02;
                    matrices[b + 3] = m10;
                    matrices[b + 4] = m11;
                    matrices[b + 5] = m12;
                    matrices[b + 6] = m20;
                    matrices[b + 7] = m21;
                    matrices[b + 8] = m22;
                    matrices[b + 9] = m30;
                    matrices[b + 10] = m31;
                    matrices[b + 11] = m32;
                }

                int ps = pointStart[i];
                int pe = pointEnd[i];
                for (int k = ps; k < pe; k += 3) {
                    float y = m01 * points[k] + m11 * points[k + 1] + m21 * points[k + 2] + m31;
                    if (y < minimum) {
                        minimum = y;
                    }
                }
            }
            return minimum;
        }

        private static void computeRotationZYX(float rx, float ry, float rz, float[] out, int off) {
            float hx = rx * 0.5F;
            float sx = org.joml.Math.sin(hx);
            float cx = org.joml.Math.cosFromSin(sx, hx);
            float hy = ry * 0.5F;
            float sy = org.joml.Math.sin(hy);
            float cy = org.joml.Math.cosFromSin(sy, hy);
            float hz = rz * 0.5F;
            float sz = org.joml.Math.sin(hz);
            float cz = org.joml.Math.cosFromSin(sz, hz);

            float cycz = cy * cz;
            float sysz = sy * sz;
            float sycz = sy * cz;
            float cysz = cy * sz;

            float qx = sx * cycz - cx * sysz;
            float qy = cx * sycz + sx * cysz;
            float qz = cx * cysz - sx * sycz;
            float qw = cx * cycz + sx * sysz;

            float x2 = qx + qx;
            float y2 = qy + qy;
            float z2 = qz + qz;
            float xx = qx * x2;
            float yy = qy * y2;
            float zz = qz * z2;
            float xy = qx * y2;
            float xz = qx * z2;
            float yz = qy * z2;
            float wx = qw * x2;
            float wy = qw * y2;
            float wz = qw * z2;

            out[off] = 1.0F - yy - zz;
            out[off + 1] = xy + wz;
            out[off + 2] = xz - wy;
            out[off + 3] = xy - wz;
            out[off + 4] = 1.0F - xx - zz;
            out[off + 5] = yz + wx;
            out[off + 6] = xz + wy;
            out[off + 7] = yz - wx;
            out[off + 8] = 1.0F - xx - yy;
        }

        private record PointKey(int x, int y, int z) { }
    }
}
