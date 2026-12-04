package com.lulan.shincolle.client.model;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Flat compiled representation of a {@link ModelPart} subtree for zero-allocation rendering.
 * <p>
 * Extracts each part's static cube quads once via public {@link ModelPart#visit} and
 * {@link ModelPart.Cube#compile}, folds provably unreferenced static subtrees into their
 * nearest dynamic ancestor's local space (preserving exact vanilla DFS vertex order),
 * exploits affine parallelogram invariance ({@code v2 = v1 + v3 - v0}) to pack each quad
 * into 20 floats and transform only 3 corners per quad, caches per-node 3x3 rotation
 * matrices using JOML-compatible half-angle quaternion math, and traverses visible nodes
 * using a flat affine matrix stack with O(1) hidden-subtree skipping.
 */
final class CompiledPartTree {
    private static final float INV_16 = 1.0F / 16.0F;
    // Packed quad layout (20 floats):
    // [0..2]   nx, ny, nz (face normal)
    // [3..7]   x0, y0, z0, u0, v0
    // [8..12]  x1, y1, z1, u1, v1
    // [13..14] u2, v2 (v2 = v1 + e, v3 = v0 + e where e = v3 - v0)
    // [15..19] dx3, dy3, dz3 (edge vector v3 - v0), u3, v3
    private static final int FLOATS_PER_QUAD = 20;
    private static final PoseStack.Pose IDENTITY_POSE = new PoseStack().last();

    private final ModelPart[] parts;
    private final int[] depths;
    private final int[] subtreeEnd;
    private final int[] quadStart;
    private final int[] quadEnd;
    private final float[] quads;

    private final float[] lastRx;
    private final float[] lastRy;
    private final float[] lastRz;
    private final float[] cachedRot;

    // Flat per-depth 3x4 affine pose matrix stack (12 floats/level) and 3x3 normal matrix stack (9 floats/level).
    // Level d holds parent matrix for nodes at depth d; level d+1 receives this node's computed matrix.
    private final float[] poseStack;
    private final float[] normStack;

    private CompiledPartTree(ModelPart[] parts, int[] depths, int[] subtreeEnd,
                             int[] quadStart, int[] quadEnd, float[] quads, int maxDepth) {
        this.parts = parts;
        this.depths = depths;
        this.subtreeEnd = subtreeEnd;
        this.quadStart = quadStart;
        this.quadEnd = quadEnd;
        this.quads = quads;
        int n = parts.length;
        this.lastRx = new float[n];
        this.lastRy = new float[n];
        this.lastRz = new float[n];
        Arrays.fill(this.lastRx, Float.NaN);
        this.cachedRot = new float[n * 9];
        // Need maxDepth + 2 levels so even a leaf at maxDepth can store into level (depth + 1) for emitQuads.
        int levels = Math.max(2, maxDepth + 2);
        this.poseStack = new float[levels * 12];
        this.normStack = new float[levels * 9];
    }

    static CompiledPartTree compile(ModelPart root) {
        return compile(root, null);
    }

    static CompiledPartTree compile(ModelPart root, IdentityHashMap<ModelPart, Boolean> dynamicParts) {
        Map<String, BuildNode> byPath = new LinkedHashMap<>();
        BuildNode rootNode = new BuildNode(root);
        byPath.put("", rootNode);

        QuadCaptureConsumer capture = new QuadCaptureConsumer();
        root.visit(new PoseStack(), (pose, path, cubeIndex, cube) -> {
            BuildNode node = resolveNode(root, byPath, path);
            capture.target = node;
            cube.compile(IDENTITY_POSE, capture, 0, 0, 1.0F, 1.0F, 1.0F, 1.0F);
        });
        capture.target = null;

        if (rootNode.quadCount == 0 && rootNode.children.isEmpty()) {
            return new CompiledPartTree(new ModelPart[0], new int[0], new int[0],
                    new int[0], new int[0], new float[0], 0);
        }

        if (dynamicParts != null) {
            markPureStatic(rootNode, dynamicParts, true);
            foldStaticSubtrees(rootNode);
        }

        int nodeCount = countNodes(rootNode);
        int totalQuadFloats = countQuadFloats(rootNode);

        ModelPart[] parts = new ModelPart[nodeCount];
        int[] depths = new int[nodeCount];
        int[] subtreeEnd = new int[nodeCount];
        int[] quadStart = new int[nodeCount];
        int[] quadEnd = new int[nodeCount];
        float[] quads = new float[totalQuadFloats];

        int[] cursor = new int[3];
        flatten(rootNode, 0, parts, depths, subtreeEnd, quadStart, quadEnd, quads, cursor);
        return new CompiledPartTree(parts, depths, subtreeEnd, quadStart, quadEnd, quads, cursor[2]);
    }

    private static boolean markPureStatic(BuildNode node, IdentityHashMap<ModelPart, Boolean> dynamicParts,
                                          boolean isRoot) {
        boolean allChildrenStatic = true;
        for (int i = 0, n = node.children.size(); i < n; i++) {
            if (!markPureStatic(node.children.get(i), dynamicParts, false)) {
                allChildrenStatic = false;
            }
        }
        ModelPart p = node.part;
        boolean selfStatic = !isRoot
                && !dynamicParts.containsKey(p)
                && p.visible
                && !p.skipDraw;
        node.pureStatic = selfStatic && allChildrenStatic;
        return node.pureStatic;
    }

    private static void foldStaticSubtrees(BuildNode parent) {
        if (parent.children.isEmpty()) {
            return;
        }
        List<BuildNode> newChildren = new ArrayList<>(parent.children.size());
        BuildNode pendingStaticRun = null;
        PoseStack scratch = new PoseStack();

        for (int i = 0, n = parent.children.size(); i < n; i++) {
            BuildNode child = parent.children.get(i);
            if (child.pureStatic) {
                // Keep folded static children separate from parent's own quads so toggling
                // parent.skipDraw skips only parent's boxes, matching vanilla ModelPart.render.
                if (pendingStaticRun == null) {
                    pendingStaticRun = new BuildNode(null);
                    newChildren.add(pendingStaticRun);
                }
                bakeStaticInto(child, scratch, pendingStaticRun);
            } else {
                pendingStaticRun = null;
                foldStaticSubtrees(child);
                newChildren.add(child);
            }
        }
        parent.children.clear();
        parent.children.addAll(newChildren);
    }

    private static void bakeStaticInto(BuildNode node, PoseStack stack, BuildNode target) {
        ModelPart p = node.part;
        stack.pushPose();
        p.translateAndRotate(stack);
        if (node.quadCount > 0) {
            PoseStack.Pose pose = stack.last();
            Matrix4f mat = pose.pose();
            Matrix3f norm = pose.normal();
            float m00 = mat.m00();
            float m01 = mat.m01();
            float m02 = mat.m02();
            float m10 = mat.m10();
            float m11 = mat.m11();
            float m12 = mat.m12();
            float m20 = mat.m20();
            float m21 = mat.m21();
            float m22 = mat.m22();
            float m30 = mat.m30();
            float m31 = mat.m31();
            float m32 = mat.m32();
            float n00 = norm.m00();
            float n01 = norm.m01();
            float n02 = norm.m02();
            float n10 = norm.m10();
            float n11 = norm.m11();
            float n12 = norm.m12();
            float n20 = norm.m20();
            float n21 = norm.m21();
            float n22 = norm.m22();

            float[] src = node.quadData;
            for (int q = 0; q < node.quadCount; q += FLOATS_PER_QUAD) {
                float lnx = src[q];
                float lny = src[q + 1];
                float lnz = src[q + 2];
                float nx = n00 * lnx + n10 * lny + n20 * lnz;
                float ny = n01 * lnx + n11 * lny + n21 * lnz;
                float nz = n02 * lnx + n12 * lny + n22 * lnz;

                float x0 = src[q + 3];
                float y0 = src[q + 4];
                float z0 = src[q + 5];
                float tx0 = m00 * x0 + m10 * y0 + m20 * z0 + m30;
                float ty0 = m01 * x0 + m11 * y0 + m21 * z0 + m31;
                float tz0 = m02 * x0 + m12 * y0 + m22 * z0 + m32;

                float x1 = src[q + 8];
                float y1 = src[q + 9];
                float z1 = src[q + 10];
                float tx1 = m00 * x1 + m10 * y1 + m20 * z1 + m30;
                float ty1 = m01 * x1 + m11 * y1 + m21 * z1 + m31;
                float tz1 = m02 * x1 + m12 * y1 + m22 * z1 + m32;

                float dx3 = src[q + 15];
                float dy3 = src[q + 16];
                float dz3 = src[q + 17];
                float tdx3 = m00 * dx3 + m10 * dy3 + m20 * dz3;
                float tdy3 = m01 * dx3 + m11 * dy3 + m21 * dz3;
                float tdz3 = m02 * dx3 + m12 * dy3 + m22 * dz3;

                target.appendPackedQuad(nx, ny, nz,
                        tx0, ty0, tz0, src[q + 6], src[q + 7],
                        tx1, ty1, tz1, src[q + 11], src[q + 12],
                        src[q + 13], src[q + 14],
                        tdx3, tdy3, tdz3, src[q + 18], src[q + 19]);
            }
        }
        for (int i = 0, n = node.children.size(); i < n; i++) {
            bakeStaticInto(node.children.get(i), stack, target);
        }
        stack.popPose();
    }

    private static BuildNode resolveNode(ModelPart root, Map<String, BuildNode> byPath, String path) {
        BuildNode existing = byPath.get(path);
        if (existing != null) {
            return existing;
        }
        int slash = path.lastIndexOf('/');
        String parentPath = slash <= 0 ? "" : path.substring(0, slash);
        String childName = path.substring(slash + 1);
        BuildNode parent = resolveNode(root, byPath, parentPath);
        ModelPart childPart = parent.part.getChild(childName);
        BuildNode node = new BuildNode(childPart);
        parent.children.add(node);
        byPath.put(path, node);
        return node;
    }

    private static int countNodes(BuildNode node) {
        int count = 1;
        for (int i = 0, n = node.children.size(); i < n; i++) {
            count += countNodes(node.children.get(i));
        }
        return count;
    }

    private static int countQuadFloats(BuildNode node) {
        int total = node.quadCount;
        for (int i = 0, n = node.children.size(); i < n; i++) {
            total += countQuadFloats(node.children.get(i));
        }
        return total;
    }

    private static void flatten(BuildNode node, int depth, ModelPart[] parts, int[] depths,
                                int[] subtreeEnd, int[] quadStart, int[] quadEnd,
                                float[] quads, int[] cursor) {
        int idx = cursor[0]++;
        if (depth > cursor[2]) {
            cursor[2] = depth;
        }
        parts[idx] = node.part;
        depths[idx] = depth;
        int qStart = cursor[1];
        if (node.quadCount > 0) {
            System.arraycopy(node.quadData, 0, quads, qStart, node.quadCount);
            cursor[1] = qStart + node.quadCount;
        }
        quadStart[idx] = qStart;
        quadEnd[idx] = cursor[1];
        for (int i = 0, n = node.children.size(); i < n; i++) {
            flatten(node.children.get(i), depth + 1, parts, depths, subtreeEnd,
                    quadStart, quadEnd, quads, cursor);
        }
        subtreeEnd[idx] = cursor[0];
    }

    void render(PoseStack.Pose basePose, VertexConsumer consumer,
                int packedLight, int packedOverlay,
                float red, float green, float blue, float alpha) {
        render(basePose.pose(), basePose.normal(), consumer,
                packedLight, packedOverlay, red, green, blue, alpha);
    }

    void render(Matrix4f basePose, Matrix3f baseNormal, VertexConsumer consumer,
                int packedLight, int packedOverlay,
                float red, float green, float blue, float alpha) {
        ModelPart[] parts = this.parts;
        int count = parts.length;
        if (count == 0) {
            return;
        }

        float[] poseStack = this.poseStack;
        float[] normStack = this.normStack;
        int[] depths = this.depths;
        int[] subtreeEnd = this.subtreeEnd;
        int[] quadStart = this.quadStart;
        int[] quadEnd = this.quadEnd;
        float[] quads = this.quads;

        poseStack[0] = basePose.m00();
        poseStack[1] = basePose.m01();
        poseStack[2] = basePose.m02();
        poseStack[3] = basePose.m10();
        poseStack[4] = basePose.m11();
        poseStack[5] = basePose.m12();
        poseStack[6] = basePose.m20();
        poseStack[7] = basePose.m21();
        poseStack[8] = basePose.m22();
        poseStack[9] = basePose.m30();
        poseStack[10] = basePose.m31();
        poseStack[11] = basePose.m32();

        normStack[0] = baseNormal.m00();
        normStack[1] = baseNormal.m01();
        normStack[2] = baseNormal.m02();
        normStack[3] = baseNormal.m10();
        normStack[4] = baseNormal.m11();
        normStack[5] = baseNormal.m12();
        normStack[6] = baseNormal.m20();
        normStack[7] = baseNormal.m21();
        normStack[8] = baseNormal.m22();

        BufferBuilder bb = consumer instanceof BufferBuilder builder ? builder : null;
        int i = 0;
        while (i < count) {
            ModelPart part = parts[i];
            int pBase = depths[i] * 12;
            int nBase = depths[i] * 9;

            if (part == null) {
                if (bb != null) {
                    emitQuadsBufferBuilder(quads, quadStart[i], quadEnd[i], poseStack, pBase, normStack, nBase,
                            bb, packedLight, packedOverlay, red, green, blue, alpha);
                } else {
                    emitQuads(quads, quadStart[i], quadEnd[i], poseStack, pBase, normStack, nBase,
                            consumer, packedLight, packedOverlay, red, green, blue, alpha);
                }
                i++;
                continue;
            }
            if (!part.visible) {
                i = subtreeEnd[i];
                continue;
            }

            int cpBase = pBase + 12;
            int cnBase = nBase + 9;
            computeNodeTransform(i, part, poseStack, pBase, cpBase, normStack, nBase, cnBase);

            if (!part.skipDraw) {
                int qs = quadStart[i];
                int qe = quadEnd[i];
                if (qs < qe) {
                    if (bb != null) {
                        emitQuadsBufferBuilder(quads, qs, qe, poseStack, cpBase, normStack, cnBase,
                                bb, packedLight, packedOverlay, red, green, blue, alpha);
                    } else {
                        emitQuads(quads, qs, qe, poseStack, cpBase, normStack, cnBase,
                                consumer, packedLight, packedOverlay, red, green, blue, alpha);
                    }
                }
            }
            i++;
        }
    }

    private void computeNodeTransform(int idx, ModelPart part,
                                      float[] poseStack, int pBase, int cpBase,
                                      float[] normStack, int nBase, int cnBase) {
        float m00 = poseStack[pBase];
        float m01 = poseStack[pBase + 1];
        float m02 = poseStack[pBase + 2];
        float m10 = poseStack[pBase + 3];
        float m11 = poseStack[pBase + 4];
        float m12 = poseStack[pBase + 5];
        float m20 = poseStack[pBase + 6];
        float m21 = poseStack[pBase + 7];
        float m22 = poseStack[pBase + 8];
        float m30 = poseStack[pBase + 9];
        float m31 = poseStack[pBase + 10];
        float m32 = poseStack[pBase + 11];

        float n00 = normStack[nBase];
        float n01 = normStack[nBase + 1];
        float n02 = normStack[nBase + 2];
        float n10 = normStack[nBase + 3];
        float n11 = normStack[nBase + 4];
        float n12 = normStack[nBase + 5];
        float n20 = normStack[nBase + 6];
        float n21 = normStack[nBase + 7];
        float n22 = normStack[nBase + 8];

        float tx = part.x;
        float ty = part.y;
        float tz = part.z;
        if (tx != 0.0F || ty != 0.0F || tz != 0.0F) {
            tx *= INV_16;
            ty *= INV_16;
            tz *= INV_16;
            m30 += m00 * tx + m10 * ty + m20 * tz;
            m31 += m01 * tx + m11 * ty + m21 * tz;
            m32 += m02 * tx + m12 * ty + m22 * tz;
        }

        float rx = part.xRot;
        float ry = part.yRot;
        float rz = part.zRot;
        if (rx != 0.0F || ry != 0.0F || rz != 0.0F) {
            int rBase = idx * 9;
            float[] cachedRot = this.cachedRot;
            if (rx != this.lastRx[idx] || ry != this.lastRy[idx] || rz != this.lastRz[idx]) {
                computeRotationZYX(rx, ry, rz, cachedRot, rBase);
                this.lastRx[idx] = rx;
                this.lastRy[idx] = ry;
                this.lastRz[idx] = rz;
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

            float tn00 = n00 * r00 + n10 * r01 + n20 * r02;
            float tn01 = n01 * r00 + n11 * r01 + n21 * r02;
            float tn02 = n02 * r00 + n12 * r01 + n22 * r02;
            float tn10 = n00 * r10 + n10 * r11 + n20 * r12;
            float tn11 = n01 * r10 + n11 * r11 + n21 * r12;
            float tn12 = n02 * r10 + n12 * r11 + n22 * r12;
            n20 = n00 * r20 + n10 * r21 + n20 * r22;
            n21 = n01 * r20 + n11 * r21 + n21 * r22;
            n22 = n02 * r20 + n12 * r21 + n22 * r22;
            n00 = tn00;
            n01 = tn01;
            n02 = tn02;
            n10 = tn10;
            n11 = tn11;
            n12 = tn12;
        }

        float scx = part.xScale;
        float scy = part.yScale;
        float scz = part.zScale;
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
            if (scx == scy && scy == scz) {
                if (scx < 0.0F) {
                    n00 = -n00;
                    n01 = -n01;
                    n02 = -n02;
                    n10 = -n10;
                    n11 = -n11;
                    n12 = -n12;
                    n20 = -n20;
                    n21 = -n21;
                    n22 = -n22;
                }
            } else {
                float ix = 1.0F / scx;
                float iy = 1.0F / scy;
                float iz = 1.0F / scz;
                float invCube = Mth.fastInvCubeRoot(ix * iy * iz);
                float nxScale = invCube * ix;
                float nyScale = invCube * iy;
                float nzScale = invCube * iz;
                n00 *= nxScale;
                n01 *= nxScale;
                n02 *= nxScale;
                n10 *= nyScale;
                n11 *= nyScale;
                n12 *= nyScale;
                n20 *= nzScale;
                n21 *= nzScale;
                n22 *= nzScale;
            }
        }

        poseStack[cpBase] = m00;
        poseStack[cpBase + 1] = m01;
        poseStack[cpBase + 2] = m02;
        poseStack[cpBase + 3] = m10;
        poseStack[cpBase + 4] = m11;
        poseStack[cpBase + 5] = m12;
        poseStack[cpBase + 6] = m20;
        poseStack[cpBase + 7] = m21;
        poseStack[cpBase + 8] = m22;
        poseStack[cpBase + 9] = m30;
        poseStack[cpBase + 10] = m31;
        poseStack[cpBase + 11] = m32;

        normStack[cnBase] = n00;
        normStack[cnBase + 1] = n01;
        normStack[cnBase + 2] = n02;
        normStack[cnBase + 3] = n10;
        normStack[cnBase + 4] = n11;
        normStack[cnBase + 5] = n12;
        normStack[cnBase + 6] = n20;
        normStack[cnBase + 7] = n21;
        normStack[cnBase + 8] = n22;
    }

    /**
     * Exact scalar equivalent of {@code new Quaternionf().rotationZYX(rz, ry, rx)} converted to a
     * column-major 3x3 rotation matrix (with single-axis fast paths).
     */
    private static void computeRotationZYX(float rx, float ry, float rz, float[] out, int off) {
        if (ry == 0.0F && rz == 0.0F) {
            float hx = rx * 0.5F;
            float sx = org.joml.Math.sin(hx);
            float cx = org.joml.Math.cosFromSin(sx, hx);
            float xx = 2.0F * sx * sx;
            float wx = 2.0F * cx * sx;
            out[off] = 1.0F;
            out[off + 1] = 0.0F;
            out[off + 2] = 0.0F;
            out[off + 3] = 0.0F;
            out[off + 4] = 1.0F - xx;
            out[off + 5] = wx;
            out[off + 6] = 0.0F;
            out[off + 7] = -wx;
            out[off + 8] = 1.0F - xx;
            return;
        }
        if (rx == 0.0F && rz == 0.0F) {
            float hy = ry * 0.5F;
            float sy = org.joml.Math.sin(hy);
            float cy = org.joml.Math.cosFromSin(sy, hy);
            float yy = 2.0F * sy * sy;
            float wy = 2.0F * cy * sy;
            out[off] = 1.0F - yy;
            out[off + 1] = 0.0F;
            out[off + 2] = -wy;
            out[off + 3] = 0.0F;
            out[off + 4] = 1.0F;
            out[off + 5] = 0.0F;
            out[off + 6] = wy;
            out[off + 7] = 0.0F;
            out[off + 8] = 1.0F - yy;
            return;
        }
        if (rx == 0.0F && ry == 0.0F) {
            float hz = rz * 0.5F;
            float sz = org.joml.Math.sin(hz);
            float cz = org.joml.Math.cosFromSin(sz, hz);
            float zz = 2.0F * sz * sz;
            float wz = 2.0F * cz * sz;
            out[off] = 1.0F - zz;
            out[off + 1] = wz;
            out[off + 2] = 0.0F;
            out[off + 3] = -wz;
            out[off + 4] = 1.0F - zz;
            out[off + 5] = 0.0F;
            out[off + 6] = 0.0F;
            out[off + 7] = 0.0F;
            out[off + 8] = 1.0F;
            return;
        }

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

    /**
     * Compact C2-friendly quad emission loop. Transforms 3 corners per quad and reconstructs
     * the 4th corner via {@code v2 = v1 + v3 - v0} (exact under any affine transform).
     */
    private static void emitQuads(float[] quads, int qs, int qe,
                                  float[] poseStack, int pBase,
                                  float[] normStack, int nBase,
                                  VertexConsumer consumer, int packedLight, int packedOverlay,
                                  float red, float green, float blue, float alpha) {
        float m00 = poseStack[pBase];
        float m01 = poseStack[pBase + 1];
        float m02 = poseStack[pBase + 2];
        float m10 = poseStack[pBase + 3];
        float m11 = poseStack[pBase + 4];
        float m12 = poseStack[pBase + 5];
        float m20 = poseStack[pBase + 6];
        float m21 = poseStack[pBase + 7];
        float m22 = poseStack[pBase + 8];
        float m30 = poseStack[pBase + 9];
        float m31 = poseStack[pBase + 10];
        float m32 = poseStack[pBase + 11];

        float n00 = normStack[nBase];
        float n01 = normStack[nBase + 1];
        float n02 = normStack[nBase + 2];
        float n10 = normStack[nBase + 3];
        float n11 = normStack[nBase + 4];
        float n12 = normStack[nBase + 5];
        float n20 = normStack[nBase + 6];
        float n21 = normStack[nBase + 7];
        float n22 = normStack[nBase + 8];

        for (int q = qs; q < qe; q += FLOATS_PER_QUAD) {
            float lnx = quads[q];
            float lny = quads[q + 1];
            float lnz = quads[q + 2];
            float nx = n00 * lnx + n10 * lny + n20 * lnz;
            float ny = n01 * lnx + n11 * lny + n21 * lnz;
            float nz = n02 * lnx + n12 * lny + n22 * lnz;

            float x0 = quads[q + 3];
            float y0 = quads[q + 4];
            float z0 = quads[q + 5];
            float wx0 = m00 * x0 + m10 * y0 + m20 * z0 + m30;
            float wy0 = m01 * x0 + m11 * y0 + m21 * z0 + m31;
            float wz0 = m02 * x0 + m12 * y0 + m22 * z0 + m32;

            float x1 = quads[q + 8];
            float y1 = quads[q + 9];
            float z1 = quads[q + 10];
            float wx1 = m00 * x1 + m10 * y1 + m20 * z1 + m30;
            float wy1 = m01 * x1 + m11 * y1 + m21 * z1 + m31;
            float wz1 = m02 * x1 + m12 * y1 + m22 * z1 + m32;

            float dx3 = quads[q + 15];
            float dy3 = quads[q + 16];
            float dz3 = quads[q + 17];
            float ex = m00 * dx3 + m10 * dy3 + m20 * dz3;
            float ey = m01 * dx3 + m11 * dy3 + m21 * dz3;
            float ez = m02 * dx3 + m12 * dy3 + m22 * dz3;

            consumer.vertex(wx0, wy0, wz0, red, green, blue, alpha,
                    quads[q + 6], quads[q + 7], packedOverlay, packedLight, nx, ny, nz);
            consumer.vertex(wx1, wy1, wz1, red, green, blue, alpha,
                    quads[q + 11], quads[q + 12], packedOverlay, packedLight, nx, ny, nz);
            consumer.vertex(wx1 + ex, wy1 + ey, wz1 + ez, red, green, blue, alpha,
                    quads[q + 13], quads[q + 14], packedOverlay, packedLight, nx, ny, nz);
            consumer.vertex(wx0 + ex, wy0 + ey, wz0 + ez, red, green, blue, alpha,
                    quads[q + 18], quads[q + 19], packedOverlay, packedLight, nx, ny, nz);
        }
    }

    /**
     * Monomorphic {@link BufferBuilder} specialization so C2 can inline {@code BufferBuilder#vertex}
     * even when multiple {@link VertexConsumer} implementations are loaded in the JVM.
     */
    private static void emitQuadsBufferBuilder(float[] quads, int qs, int qe,
                                               float[] poseStack, int pBase,
                                               float[] normStack, int nBase,
                                               BufferBuilder bb, int packedLight, int packedOverlay,
                                               float red, float green, float blue, float alpha) {
        float m00 = poseStack[pBase];
        float m01 = poseStack[pBase + 1];
        float m02 = poseStack[pBase + 2];
        float m10 = poseStack[pBase + 3];
        float m11 = poseStack[pBase + 4];
        float m12 = poseStack[pBase + 5];
        float m20 = poseStack[pBase + 6];
        float m21 = poseStack[pBase + 7];
        float m22 = poseStack[pBase + 8];
        float m30 = poseStack[pBase + 9];
        float m31 = poseStack[pBase + 10];
        float m32 = poseStack[pBase + 11];

        float n00 = normStack[nBase];
        float n01 = normStack[nBase + 1];
        float n02 = normStack[nBase + 2];
        float n10 = normStack[nBase + 3];
        float n11 = normStack[nBase + 4];
        float n12 = normStack[nBase + 5];
        float n20 = normStack[nBase + 6];
        float n21 = normStack[nBase + 7];
        float n22 = normStack[nBase + 8];

        for (int q = qs; q < qe; q += FLOATS_PER_QUAD) {
            float lnx = quads[q];
            float lny = quads[q + 1];
            float lnz = quads[q + 2];
            float nx = n00 * lnx + n10 * lny + n20 * lnz;
            float ny = n01 * lnx + n11 * lny + n21 * lnz;
            float nz = n02 * lnx + n12 * lny + n22 * lnz;

            float x0 = quads[q + 3];
            float y0 = quads[q + 4];
            float z0 = quads[q + 5];
            float wx0 = m00 * x0 + m10 * y0 + m20 * z0 + m30;
            float wy0 = m01 * x0 + m11 * y0 + m21 * z0 + m31;
            float wz0 = m02 * x0 + m12 * y0 + m22 * z0 + m32;

            float x1 = quads[q + 8];
            float y1 = quads[q + 9];
            float z1 = quads[q + 10];
            float wx1 = m00 * x1 + m10 * y1 + m20 * z1 + m30;
            float wy1 = m01 * x1 + m11 * y1 + m21 * z1 + m31;
            float wz1 = m02 * x1 + m12 * y1 + m22 * z1 + m32;

            float dx3 = quads[q + 15];
            float dy3 = quads[q + 16];
            float dz3 = quads[q + 17];
            float ex = m00 * dx3 + m10 * dy3 + m20 * dz3;
            float ey = m01 * dx3 + m11 * dy3 + m21 * dz3;
            float ez = m02 * dx3 + m12 * dy3 + m22 * dz3;

            bb.vertex(wx0, wy0, wz0, red, green, blue, alpha,
                    quads[q + 6], quads[q + 7], packedOverlay, packedLight, nx, ny, nz);
            bb.vertex(wx1, wy1, wz1, red, green, blue, alpha,
                    quads[q + 11], quads[q + 12], packedOverlay, packedLight, nx, ny, nz);
            bb.vertex(wx1 + ex, wy1 + ey, wz1 + ez, red, green, blue, alpha,
                    quads[q + 13], quads[q + 14], packedOverlay, packedLight, nx, ny, nz);
            bb.vertex(wx0 + ex, wy0 + ey, wz0 + ez, red, green, blue, alpha,
                    quads[q + 18], quads[q + 19], packedOverlay, packedLight, nx, ny, nz);
        }
    }

    private static final class BuildNode {
        final ModelPart part;
        final List<BuildNode> children = new ArrayList<>(4);
        float[] quadData = new float[0];
        int quadCount;
        boolean pureStatic;

        BuildNode(ModelPart part) {
            this.part = part;
        }

        void appendPackedQuad(float nx, float ny, float nz,
                              float x0, float y0, float z0, float u0, float v0,
                              float x1, float y1, float z1, float u1, float v1,
                              float u2, float v2,
                              float x3, float y3, float z3, float u3, float v3) {
            int needed = this.quadCount + FLOATS_PER_QUAD;
            if (needed > this.quadData.length) {
                int newLen = Math.max(needed, this.quadData.length == 0 ? FLOATS_PER_QUAD * 6 : this.quadData.length * 2);
                this.quadData = Arrays.copyOf(this.quadData, newLen);
            }
            int p = this.quadCount;
            float[] d = this.quadData;
            d[p] = nx;
            d[p + 1] = ny;
            d[p + 2] = nz;
            d[p + 3] = x0;
            d[p + 4] = y0;
            d[p + 5] = z0;
            d[p + 6] = u0;
            d[p + 7] = v0;
            d[p + 8] = x1;
            d[p + 9] = y1;
            d[p + 10] = z1;
            d[p + 11] = u1;
            d[p + 12] = v1;
            d[p + 13] = u2;
            d[p + 14] = v2;
            d[p + 15] = x3;
            d[p + 16] = y3;
            d[p + 17] = z3;
            d[p + 18] = u3;
            d[p + 19] = v3;
            this.quadCount = needed;
        }
    }

    private static final class QuadCaptureConsumer implements VertexConsumer {
        BuildNode target;
        private final float[] verts = new float[20];
        private float nx;
        private float ny;
        private float nz;
        private int vertIdx;

        @Override
        public void vertex(float x, float y, float z, float red, float green, float blue, float alpha,
                           float texU, float texV, int overlayUV, int lightmapUV,
                           float normalX, float normalY, float normalZ) {
            if (this.vertIdx == 0) {
                this.nx = normalX;
                this.ny = normalY;
                this.nz = normalZ;
            }
            int off = this.vertIdx * 5;
            this.verts[off] = x;
            this.verts[off + 1] = y;
            this.verts[off + 2] = z;
            this.verts[off + 3] = texU;
            this.verts[off + 4] = texV;
            this.vertIdx++;
            if (this.vertIdx == 4) {
                float[] v = this.verts;
                this.target.appendPackedQuad(this.nx, this.ny, this.nz,
                        v[0], v[1], v[2], v[3], v[4],
                        v[5], v[6], v[7], v[8], v[9],
                        v[13], v[14],
                        v[15] - v[0], v[16] - v[1], v[17] - v[2], v[18], v[19]);
                this.vertIdx = 0;
            }
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            return this;
        }

        @Override
        public VertexConsumer color(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {
        }

        @Override
        public void defaultColor(int r, int g, int b, int a) {
        }

        @Override
        public void unsetDefaultColor() {
        }
    }
}
