package com.xm666.npcragdolls.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.raiiiden.ragdollified.MobPoseCapture;
import com.raiiiden.ragdollified.RagdollBodyFactory;
import com.raiiiden.ragdollified.RagdollPart;
import com.raiiiden.ragdollified.physics.*;
import com.xm666.npcragdolls.handler.NpcPartTransforms;
import com.xm666.npcragdolls.handler.NpcPhysicsScale;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import javax.vecmath.Quat4f;
import javax.vecmath.Vector3f;
import java.util.List;

@Mixin(value = RagdollBodyFactory.class, remap = false)
public abstract class RagdollBodyFactoryMixin {
    @WrapOperation(method = "box", at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/physics/PhysicsWorld;createBoxShape(FFF)Lcom/raiiiden/ragdollified/physics/PhysicsShape;"))
    private static PhysicsShape npcragdolls$scaleBox(PhysicsWorld world, float x, float y, float z,
                                                     Operation<PhysicsShape> original) {
        var scale = NpcPhysicsScale.current();
        float factor = scale == null ? 1.0F : scale.factor();
        return original.call(world, x * factor, y * factor, z * factor);
    }

    @WrapOperation(method = "buildHumanoid", at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/RagdollBodyFactory;box(Lcom/raiiiden/ragdollified/physics/PhysicsWorld;Ljavax/vecmath/Vector3f;)Lcom/raiiiden/ragdollified/physics/PhysicsShape;"), require = 6)
    private static PhysicsShape npcragdolls$scaleHumanoidBox(PhysicsWorld world, Vector3f extents,
                                                             Operation<PhysicsShape> original,
                                                             @Local(argsOnly = true) List<PhysicsBody> bodies) {
        var scale = NpcPhysicsScale.current();
        if (scale != null && scale.parts() != NpcPartTransforms.DEFAULT) {
            // The humanoid factory appends bodies in RagdollPart.index order.
            extents = scale.parts().forPart(RagdollPart.byIndex(bodies.size())).scaleExtents(extents);
        }
        return original.call(world, extents);
    }

    @WrapOperation(method = "buildHumanoid", at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/RagdollBodyFactory;makePart(Lcom/raiiiden/ragdollified/physics/PhysicsWorld;Lcom/raiiiden/ragdollified/physics/PhysicsShape;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Quat4f;FLjavax/vecmath/Vector3f;)Lcom/raiiiden/ragdollified/physics/PhysicsBody;"), require = 6)
    private static PhysicsBody npcragdolls$placeHumanoidPart(PhysicsWorld world, PhysicsShape shape, Vector3f position,
                                                             Quat4f rotation, float mass, Vector3f velocity,
                                                             Operation<PhysicsBody> original,
                                                             @Local(argsOnly = true) List<PhysicsBody> bodies,
                                                             @Local(argsOnly = true) Quat4f rootRotation,
                                                             @Local(argsOnly = true, ordinal = 0) boolean baby,
                                                             @Local(argsOnly = true, ordinal = 1) boolean babyBigHead) {
        var scale = NpcPhysicsScale.current();
        if (scale != null && scale.parts() != NpcPartTransforms.DEFAULT) {
            RagdollPart part = RagdollPart.byIndex(bodies.size());
            var transform = scale.parts().forPart(part);
            if (transform != NpcPartTransforms.Part.DEFAULT) {
                float meshScale = baby ? part == RagdollPart.HEAD && babyBigHead ? 0.75F : 0.5F : 1.0F;
                position = transform.placeCenter(position, part, rootRotation, rotation, meshScale);
            }
        }
        return original.call(world, shape, position, rotation, mass, velocity);
    }

    @ModifyArg(method = "makePart", index = 1, at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/physics/PhysicsWorld;createDynamicBody(Lcom/raiiiden/ragdollified/physics/PhysicsShape;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Quat4f;Lcom/raiiiden/ragdollified/physics/BodyProperties;)Lcom/raiiiden/ragdollified/physics/PhysicsBody;"))
    private static Vector3f npcragdolls$scalePartPosition(Vector3f position) {
        var scale = NpcPhysicsScale.current();
        if (scale == null || scale.factor() == 1.0F) {
            return position;
        }
        var scaledPosition = new Vector3f(position);
        scale.scalePosition(scaledPosition, scale.factor());
        return scaledPosition;
    }

    @WrapOperation(method = {
            "poseBox(Lcom/raiiiden/ragdollified/MobPoseCapture$MobPose;Lcom/raiiiden/ragdollified/RagdollPart;Ljavax/vecmath/Vector3f;)Ljavax/vecmath/Vector3f;",
            "poseBox(Lcom/raiiiden/ragdollified/MobPoseCapture$MobPose;FLcom/raiiiden/ragdollified/RagdollPart;Ljavax/vecmath/Vector3f;)Ljavax/vecmath/Vector3f;"
    }, at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/MobPoseCapture$MobPose;extentsFor(Lcom/raiiiden/ragdollified/RagdollPart;)Ljavax/vecmath/Vector3f;"), require = 2)
    private static Vector3f npcragdolls$useRigExtents(MobPoseCapture.MobPose pose, RagdollPart part,
                                                      Operation<Vector3f> original) {
        return NpcPhysicsScale.current() == null ? original.call(pose, part) : null;
    }

    // Let the factory calculate anchors in its original coordinate system.
    @ModifyReturnValue(method = "wt", at = @At("RETURN"))
    private static PhysTransform npcragdolls$unscaleJointPosition(PhysTransform transform) {
        var scale = NpcPhysicsScale.current();
        if (scale != null && scale.factor() != 1.0F) {
            scale.scalePosition(transform.origin, 1.0F / scale.factor());
        }
        return transform;
    }

    @WrapOperation(method = "halfExtentsOf", at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/physics/PhysicsShape;getHalfExtents(Ljavax/vecmath/Vector3f;)V"))
    private static void npcragdolls$unscaleJointExtents(PhysicsShape shape, Vector3f extents,
                                                        Operation<Void> original) {
        original.call(shape, extents);
        var scale = NpcPhysicsScale.current();
        if (scale != null && scale.factor() != 1.0F) {
            extents.scale(1.0F / scale.factor());
        }
    }

    @WrapOperation(method = "joint(Lcom/raiiiden/ragdollified/physics/PhysicsWorld;Lcom/raiiiden/ragdollified/physics/PhysicsBody;Lcom/raiiiden/ragdollified/physics/PhysicsBody;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Vector3f;ZZ)Lcom/raiiiden/ragdollified/physics/PhysicsConstraint;",
            at = @At(value = "INVOKE",
                    target = "Lcom/raiiiden/ragdollified/physics/PhysicsWorld;createSixDofConstraint(Lcom/raiiiden/ragdollified/physics/PhysicsBody;Lcom/raiiiden/ragdollified/physics/PhysicsBody;Lcom/raiiiden/ragdollified/physics/PhysTransform;Lcom/raiiiden/ragdollified/physics/PhysTransform;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Vector3f;)Lcom/raiiiden/ragdollified/physics/PhysicsConstraint;"))
    private static PhysicsConstraint npcragdolls$scaleJoint(
            PhysicsWorld world, PhysicsBody bodyA, PhysicsBody bodyB, PhysTransform frameA, PhysTransform frameB,
            Vector3f lower, Vector3f upper, Vector3f angularLower, Vector3f angularUpper,
            Operation<PhysicsConstraint> original) {
        var scale = NpcPhysicsScale.current();
        if (scale != null && scale.factor() != 1.0F) {
            frameA.origin.scale(scale.factor());
            frameB.origin.scale(scale.factor());
            lower = new Vector3f(lower);
            upper = new Vector3f(upper);
            lower.scale(scale.factor());
            upper.scale(scale.factor());
        }
        return original.call(world, bodyA, bodyB, frameA, frameB, lower, upper, angularLower, angularUpper);
    }
}
