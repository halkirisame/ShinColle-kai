package com.lulan.shincolle.client.visual;

import com.lulan.shincolle.visualdata.ShipHeadLook;
import com.lulan.shincolle.visualdata.ShipVisualPresentation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.loading.object.BakedModelFactory;
import software.bernie.geckolib.loading.object.GeometryTree;
import software.bernie.geckolib.model.GeoModel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Mutable baked bones belong to this one entity, never to the shared resource snapshot. */
public final class ShipVisualGeoModel extends GeoModel<ShipVisualAnimatable> {
    private static final GeoBone[] NO_BONES = new GeoBone[0];
    private static final HeadFollowBinding[] NO_HEAD_FOLLOW = new HeadFollowBinding[0];
    private static final ExpressionBinding[] NO_EXPRESSIONS = new ExpressionBinding[0];

    private final ShipVisuals.Loaded visual;
    private final boolean hasGlowBones;
    private final boolean hasLodBones;
    private final boolean hasRootRole;
    private final float definitionScale;
    private BakedGeoModel baked;
    private GeoBone rootBone;
    private GeoBone headBone;
    private GeoBone equipmentBone;
    private GeoBone[] appearanceBones = NO_BONES;
    private HeadFollowBinding[] headFollowBindings = NO_HEAD_FOLLOW;
    private ExpressionBinding[] expressionBindings = NO_EXPRESSIONS;
    private ShipVisualPose.SupportSampler supportSampler = ShipVisualPose.SupportSampler.EMPTY;
    private Animation cachedAnimation;
    private Set<String> cachedAnimatedBones;

    public ShipVisualGeoModel(ShipVisuals.Loaded visual) {
        this.visual = visual;
        this.hasGlowBones = !visual.glowBones().isEmpty();
        this.hasLodBones = !visual.lodBones().isEmpty();
        this.hasRootRole = visual.rig().containsKey("root");
        this.definitionScale = visual.definition().scale();
    }

    @Override
    public ResourceLocation getModelResource(ShipVisualAnimatable entity) {
        return visual.definition().model();
    }

    @Override
    public ResourceLocation getTextureResource(ShipVisualAnimatable entity) {
        return entity.texture() == null ? visual.definition().texture() : entity.texture();
    }

    @Override
    public ResourceLocation getAnimationResource(ShipVisualAnimatable entity) {
        return visual.definition().animation();
    }

    @Override
    public BakedGeoModel getBakedModel(ResourceLocation resource) {
        if (baked == null) {
            baked = BakedModelFactory.getForNamespace(resource.getNamespace())
                    .constructGeoModel(GeometryTree.fromModel(visual.geometry()));
            getAnimationProcessor().setActiveModel(baked);
            cacheBoneBindings(baked);
        }
        return baked;
    }

    private void cacheBoneBindings(BakedGeoModel model) {
        String rootRole = visual.rig().get("root");
        this.rootBone = rootRole == null ? null : model.getBone(rootRole).orElse(null);

        String headRole = visual.rig().get("head");
        this.headBone = headRole == null ? null : model.getBone(headRole).orElse(null);

        String equipmentRole = visual.rig().get("equipment");
        this.equipmentBone = equipmentRole == null ? null : model.getBone(equipmentRole).orElse(null);

        List<String> appNames = visual.definition().appearanceBones();
        if (!appNames.isEmpty()) {
            GeoBone[] resolved = new GeoBone[appNames.size()];
            for (int i = 0; i < appNames.size(); i++) {
                resolved[i] = model.getBone(appNames.get(i)).orElse(null);
            }
            this.appearanceBones = resolved;
        }

        var follow = visual.definition().headFollow();
        List<String> followNames = follow.bones();
        if (!followNames.isEmpty()) {
            List<HeadFollowBinding> bindings = new ArrayList<>(followNames.size());
            for (String name : followNames) {
                GeoBone bone = model.getBone(name).orElse(null);
                if (bone != null) {
                    var axes = follow.overrides().get(name);
                    float x = axes == null ? follow.coefficient() : axes.x();
                    float z = axes == null ? follow.coefficient() : axes.z();
                    bindings.add(new HeadFollowBinding(name, bone, x, z));
                }
            }
            this.headFollowBindings = bindings.toArray(NO_HEAD_FOLLOW);
        }

        var expressions = visual.expressions();
        if (!expressions.isEmpty()) {
            List<ExpressionBinding> bindings = new ArrayList<>(expressions.size());
            for (var entry : expressions.entrySet()) {
                String slot = entry.getKey();
                List<String> boneNames = entry.getValue();
                GeoBone[] resolved = new GeoBone[boneNames.size()];
                for (int i = 0; i < boneNames.size(); i++) {
                    resolved[i] = model.getBone(boneNames.get(i)).orElse(null);
                }
                bindings.add(new ExpressionBinding(
                        slot, visual.definition().expressions().containsKey(slot), resolved));
            }
            this.expressionBindings = bindings.toArray(NO_EXPRESSIONS);
        }

        this.supportSampler = hasRootRole
                ? ShipVisualPose.SupportSampler.compile(model, visual.rig())
                : ShipVisualPose.SupportSampler.EMPTY;
    }

    @Override
    public Animation getAnimation(ShipVisualAnimatable entity, String clip) {
        return visual.animations().getAnimation(clip);
    }

    @Override
    public void setCustomAnimations(ShipVisualAnimatable entity, long instanceId,
                                    AnimationState<ShipVisualAnimatable> state) {
        applyPresentation(entity.expression(state.getPartialTick()), entity.appearanceState());
        GeoBone head = this.headBone;
        if (head != null) {
            var data = state.getData(DataTickets.ENTITY_MODEL_DATA);
            var rest = head.getInitialSnapshot();
            boolean driven = clipRotates(state, head.getName());
            head.setRotX(ShipHeadLook.compose(head.getRotX(), rest.getRotX(),
                    data == null ? 0 : data.headPitch() * Mth.DEG_TO_RAD, driven));
            head.setRotY(ShipHeadLook.compose(head.getRotY(), rest.getRotY(),
                    data == null ? 0 : data.netHeadYaw() * Mth.DEG_TO_RAD, driven));
            head.setRotZ(ShipHeadLook.compose(head.getRotZ(), rest.getRotZ(),
                    entity.headTilt(state.getPartialTick()), driven));
            applyHeadFollow(head.getRotX(), head.getRotZ(), state);
        }
    }

    private void applyHeadFollow(float headX, float headZ, AnimationState<ShipVisualAnimatable> state) {
        for (HeadFollowBinding binding : this.headFollowBindings) {
            GeoBone bone = binding.bone;
            var rest = bone.getInitialSnapshot();
            boolean driven = clipRotates(state, binding.name);
            bone.setRotX(ShipHeadLook.compose(bone.getRotX(), rest.getRotX(), -binding.x * headX, driven));
            bone.setRotZ(ShipHeadLook.compose(bone.getRotZ(), rest.getRotZ(), -binding.z * headZ, driven));
        }
    }

    /** Whether the playing clip animates the bone, so the engine rewrites it on every frame. */
    private boolean clipRotates(AnimationState<ShipVisualAnimatable> state, String bone) {
        var queued = state.getController().getCurrentAnimation();
        if (queued == null) {
            return false;
        }
        Animation anim = queued.animation();
        if (anim != this.cachedAnimation) {
            this.cachedAnimation = anim;
            var boneAnimations = anim.boneAnimations();
            Set<String> names = new HashSet<>(boneAnimations.length * 2 + 1);
            for (var ba : boneAnimations) {
                names.add(ba.boneName());
            }
            this.cachedAnimatedBones = names;
        }
        return this.cachedAnimatedBones.contains(bone);
    }

    void applyPresentation(ShipVisualPresentation.Expression expression, int appearanceState) {
        for (ExpressionBinding binding : this.expressionBindings) {
            GeoBone[] bones = binding.bones;
            int count = bones.length;
            for (int index = 0; index < count; index++) {
                GeoBone bone = bones[index];
                if (bone != null) {
                    var visibility = ShipVisualPresentation.visibility(
                            binding.slot, index, expression, binding.configured, count);
                    bone.setHidden(!visibility.visible());
                    bone.setRotY(visibility.flipped() ? 3.14159F : 0);
                }
            }
        }
        GeoBone equipment = this.equipmentBone;
        if (equipment != null) {
            boolean equipmentHidden = !ShipVisualPresentation.equipmentVisible(appearanceState);
            equipment.setHidden(equipmentHidden);
            equipment.setChildrenHidden(equipmentHidden);
        }
        GeoBone[] appBones = this.appearanceBones;
        for (int index = 0; index < appBones.length; index++) {
            GeoBone bone = appBones[index];
            if (bone != null) {
                boolean hidden = !ShipVisualPresentation.appearanceBoneVisible(appearanceState, index);
                bone.setHidden(hidden);
                bone.setChildrenHidden(hidden);
            }
        }
    }

    /** Identity check against the cached root bone for hot-loop renderer hooks. */
    public boolean isRootBone(GeoBone bone) {
        return bone != null && bone == this.rootBone;
    }

    /** Applied only to the drawing matrix, never fed back into animation snapshots or entity position. */
    public float postureOffset(boolean active) {
        if (!active || baked == null || !hasRootRole) {
            return 0;
        }
        return ShipVisualPresentation.postureLift(true, supportSampler.minimumSupportY(), definitionScale)
                / definitionScale;
    }

    public int packedLight(GeoBone bone, int light) {
        return hasGlowBones && visual.glowBones().contains(bone.getName()) ? 0xF000F0 : light;
    }

    public boolean skipBone(GeoBone bone, boolean distant) {
        return distant && hasLodBones && visual.lodBones().contains(bone.getName());
    }

    private record HeadFollowBinding(String name, GeoBone bone, float x, float z) { }

    private record ExpressionBinding(String slot, boolean configured, GeoBone[] bones) { }
}
