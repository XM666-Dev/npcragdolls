package com.xm666.npcragdolls.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.ragdollified.RagdollPart;
import com.raiiiden.ragdollified.RagdollTransform;
import com.raiiiden.ragdollified.client.ClientDetachedLimb;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import com.raiiiden.ragdollified.client.ClientRagdollRenderer;
import com.xm666.npcragdolls.handler.NpcRagdollScale;
import com.xm666.npcragdolls.handler.NpcRagdollTint;
import com.xm666.npcragdolls.handler.TintedVertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import javax.vecmath.Vector3f;

@Mixin(value = ClientRagdollRenderer.class, remap = false)
public abstract class ClientRagdollRendererMixin {
    @ModifyVariable(method = "renderMobRagdoll", at = @At("HEAD"), argsOnly = true)
    private static MultiBufferSource npcragdolls$tintMobBuffers(MultiBufferSource buffers, ClientRagdoll ragdoll) {
        return npcragdolls$tintBuffers(buffers, ragdoll);
    }

    @ModifyVariable(method = "renderMobLimb", at = @At("HEAD"), argsOnly = true)
    private static MultiBufferSource npcragdolls$tintMobLimbBuffers(MultiBufferSource buffers, ClientDetachedLimb limb) {
        ClientRagdoll source = limb.getSourceRagdoll();
        return source == null ? buffers : npcragdolls$tintBuffers(buffers, source);
    }

    @Unique
    private static MultiBufferSource npcragdolls$tintBuffers(MultiBufferSource buffers, ClientRagdoll ragdoll) {
        int tint = ((NpcRagdollTint) ragdoll).npcragdolls$getTint();
        return tint == 0xFFFFFF ? buffers : type -> new TintedVertexConsumer(buffers.getBuffer(type), tint);
    }

    @WrapOperation(method = "renderMobRagdoll", remap = true, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private static void npcragdolls$scaleNpcModel(PoseStack stack, float x, float y, float z,
                                                  Operation<Void> original, @Local(argsOnly = true) ClientRagdoll ragdoll) {
        original.call(stack, x, y, z);
        npcragdolls$scaleMesh(stack, ragdoll);
    }

    @WrapOperation(method = "renderDetachedLimb", remap = true, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private static void npcragdolls$scaleNpcLimb(PoseStack stack, float x, float y, float z,
                                                 Operation<Void> original, @Local(argsOnly = true) ClientDetachedLimb limb) {
        original.call(stack, x, y, z);
        ClientRagdoll source = limb.getSourceRagdoll();
        if (source != null) {
            npcragdolls$scaleMesh(stack, source);
        }
    }

    @ModifyExpressionValue(method = "renderMobRagdoll", at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/client/ClientRagdoll;getSmoothedTransform(Lcom/raiiiden/ragdollified/RagdollPart;)Lcom/raiiiden/ragdollified/RagdollTransform;"), require = 6)
    private static RagdollTransform npcragdolls$adjustPartOffset(RagdollTransform transform,
                                                                 @Local(argsOnly = true) ClientRagdoll ragdoll) {
        return npcragdolls$meshSpace(transform, ragdoll);
    }

    @ModifyExpressionValue(method = "bodyTransform", at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/client/ClientRagdoll;getSmoothedTransform(I)Lcom/raiiiden/ragdollified/RagdollTransform;"))
    private static RagdollTransform npcragdolls$adjustExtraPartOffset(RagdollTransform transform,
                                                                      @Local(argsOnly = true) ClientRagdoll ragdoll) {
        return npcragdolls$meshSpace(transform, ragdoll);
    }

    @Unique
    private static void npcragdolls$scaleMesh(PoseStack stack, ClientRagdoll ragdoll) {
        float factor = ((NpcRagdollScale) ragdoll).npcragdolls$getModelScale();
        if (factor != 1.0F) {
            stack.scale(factor, factor, factor);
        }
    }

    @Unique
    private static RagdollTransform npcragdolls$meshSpace(RagdollTransform transform, ClientRagdoll ragdoll) {
        float factor = ((NpcRagdollScale) ragdoll).npcragdolls$getModelScale();
        if (factor == 1.0F || transform == null || transform.partId == RagdollPart.TORSO.index) {
            return transform;
        }
        RagdollTransform torso = ragdoll.getSmoothedTransform(RagdollPart.TORSO);
        if (torso == null) {
            return transform;
        }
        // The pose stack scales the model, while simulated body positions are already in world units.
        var position = new Vector3f(transform.position);
        position.sub(torso.position);
        position.scaleAdd(1.0F / factor, torso.position);
        return new RagdollTransform(transform.partId, position, transform.rotation);
    }
}
