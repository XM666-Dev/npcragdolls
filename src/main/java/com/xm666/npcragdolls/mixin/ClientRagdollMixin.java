package com.xm666.npcragdolls.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.raiiiden.ragdollified.GenericRig;
import com.raiiiden.ragdollified.MobModelHelper;
import com.raiiiden.ragdollified.MobPoseCapture;
import com.raiiiden.ragdollified.RagdollBodyFactory;
import com.raiiiden.ragdollified.client.ClientPhysicsWorld;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import com.raiiiden.ragdollified.physics.PhysicsBody;
import com.raiiiden.ragdollified.physics.PhysicsConstraint;
import com.raiiiden.ragdollified.physics.PhysicsWorld;
import com.xm666.npcragdolls.handler.NpcPartTransforms;
import com.xm666.npcragdolls.handler.NpcPhysicsScale;
import com.xm666.npcragdolls.handler.NpcRagdollScale;
import com.xm666.npcragdolls.handler.NpcRagdollTint;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.vecmath.Quat4f;
import javax.vecmath.Vector3f;
import java.util.List;

@Mixin(value = ClientRagdoll.class, remap = false)
public abstract class ClientRagdollMixin implements NpcRagdollTint, NpcRagdollScale {
    @Unique
    private int npcragdolls$tint = 0xFFFFFF;

    @Unique
    private float npcragdolls$modelScale = 1.0F;

    @Unique
    private NpcPartTransforms npcragdolls$partTransforms = NpcPartTransforms.DEFAULT;

    @Inject(method = "<init>", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER,
            target = "Lcom/raiiiden/ragdollified/client/ClientRagdoll;scale:F"))
    private void npcragdolls$copyNpcAppearance(ClientRagdoll.SpawnData data, ClientPhysicsWorld world, CallbackInfo ci) {
        npcragdolls$tint = ((NpcRagdollTint) data).npcragdolls$getTint();
        npcragdolls$modelScale = ((NpcRagdollScale) data).npcragdolls$getModelScale();
        npcragdolls$partTransforms = ((NpcRagdollScale) data).npcragdolls$getPartTransforms();
    }

    @WrapOperation(method = "createRagdollBodies", at = @At(value = "FIELD",
            target = "Lcom/raiiiden/ragdollified/client/ClientRagdoll$SpawnData;scale:F"), require = 2)
    private float npcragdolls$unscaledSpawnHeight(ClientRagdoll.SpawnData data, Operation<Float> original) {
        return original.call(data) / npcragdolls$modelScale;
    }

    @WrapOperation(method = "createRagdollBodies", at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/RagdollBodyFactory;build(Lcom/raiiiden/ragdollified/physics/PhysicsWorld;Ljava/util/List;Ljava/util/List;Lcom/raiiiden/ragdollified/MobModelHelper$ModelType;Ljavax/vecmath/Vector3f;Ljavax/vecmath/Quat4f;FLjavax/vecmath/Vector3f;Lcom/raiiiden/ragdollified/MobPoseCapture$MobPose;Lcom/raiiiden/ragdollified/RagdollBodyFactory$BodyProfile;ZZLcom/raiiiden/ragdollified/GenericRig;F)V"))
    private void npcragdolls$buildScaledRagdoll(PhysicsWorld world, List<PhysicsBody> parts,
                                                List<PhysicsConstraint> joints, MobModelHelper.ModelType model, Vector3f origin, Quat4f rotation,
                                                float scale, Vector3f velocity, MobPoseCapture.MobPose pose, RagdollBodyFactory.BodyProfile profile,
                                                boolean baby, boolean scaleHead, GenericRig rig, float meshScale, Operation<Void> original,
                                                @Local(argsOnly = true) ClientRagdoll.SpawnData data) {
        float factor = npcragdolls$modelScale;
        if (factor == 1.0F && npcragdolls$partTransforms == NpcPartTransforms.DEFAULT) {
            original.call(world, parts, joints, model, origin, rotation, scale, velocity, pose, profile,
                    baby, scaleHead, rig, meshScale);
            return;
        }

        var position = data.position;
        var scaling = new NpcPhysicsScale(factor, new Vector3f((float) position.x, (float) position.y, (float) position.z),
                npcragdolls$partTransforms);
        // Render capture can already have scaled positions. Keep its rotations and use the rig's placement.
        MobPoseCapture.MobPose rotations = pose == null ? null : pose.withOrigin(null);
        scaling.run(() -> original.call(world, parts, joints, model, origin, rotation, scale / factor, velocity,
                rotations, profile, baby, scaleHead, rig, meshScale));
    }

    @Override
    public int npcragdolls$getTint() {
        return npcragdolls$tint;
    }

    @Override
    public float npcragdolls$getModelScale() {
        return npcragdolls$modelScale;
    }

    @Override
    public NpcPartTransforms npcragdolls$getPartTransforms() {
        return npcragdolls$partTransforms;
    }
}
