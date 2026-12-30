package com.xm666.npcragdolls.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.ragdollified.RagdollPart;
import noppes.npcs.ModelData;
import noppes.npcs.ModelPartConfig;
import org.joml.Quaternionf;

import javax.vecmath.Quat4f;
import javax.vecmath.Vector3f;

public record NpcPartTransforms(Part torso, Part head, Part leftLeg, Part rightLeg, Part leftArm, Part rightArm) {
    public static final NpcPartTransforms DEFAULT = new NpcPartTransforms(
            Part.DEFAULT, Part.DEFAULT, Part.DEFAULT, Part.DEFAULT, Part.DEFAULT, Part.DEFAULT);

    public static NpcPartTransforms capture(ModelData data) {
        var transforms = new NpcPartTransforms(Part.capture(data.body), Part.capture(data.head),
                Part.capture(data.leg1), Part.capture(data.leg2), Part.capture(data.arm1), Part.capture(data.arm2));
        return DEFAULT.equals(transforms) ? DEFAULT : transforms;
    }

    public Part forPart(RagdollPart part) {
        if (part == null) {
            return Part.DEFAULT;
        }
        return switch (part) {
            case TORSO -> torso;
            case HEAD -> head;
            case LEFT_LEG -> leftLeg;
            case RIGHT_LEG -> rightLeg;
            case LEFT_ARM -> leftArm;
            case RIGHT_ARM -> rightArm;
        };
    }

    public record Part(float scaleX, float scaleY, float scaleZ, float transX, float transY, float transZ) {
        public static final Part DEFAULT = new Part(1, 1, 1, 0, 0, 0);

        static Part capture(ModelPartConfig config) {
            if (config == null) {
                return DEFAULT;
            }
            var part = new Part(finite(config.scaleX, 1), finite(config.scaleY, 1), finite(config.scaleZ, 1),
                    finite(config.transX, 0), finite(config.transY, 0), finite(config.transZ, 0));
            return DEFAULT.equals(part) ? DEFAULT : part;
        }

        public boolean hasScale() {
            return scaleX != 1 || scaleY != 1 || scaleZ != 1;
        }

        public void scaleMesh(PoseStack stack) {
            stack.scale(nonzero(scaleX), nonzero(scaleY), nonzero(scaleZ));
        }

        public Vector3f scaleExtents(Vector3f extents) {
            return hasScale() ? new Vector3f(
                    Math.max(0.001F, Math.abs(extents.x * scaleX)),
                    Math.max(0.001F, Math.abs(extents.y * scaleY)),
                    Math.max(0.001F, Math.abs(extents.z * scaleZ))) : extents;
        }

        public Vector3f placeCenter(Vector3f position, RagdollPart part, Quat4f rootRotation,
                                    Quat4f partRotation, float meshScale) {
            // The humanoid meshes are centered on their bodies. Scaling around the original
            // model pivot moves that center, while the configured translation is in root axes.
            float centerX = switch (part) {
                case LEFT_ARM -> 1.0F / 16;
                case RIGHT_ARM -> -1.0F / 16;
                default -> 0;
            };
            float centerY = switch (part) {
                case HEAD -> -4.0F / 16;
                case LEFT_ARM, RIGHT_ARM -> 4.0F / 16;
                default -> 6.0F / 16;
            };
            // Ragdollified rotates the model by 180 degrees around Z relative to the physics body.
            var centerShift = rotate(partRotation, -centerX * (scaleX - 1), -centerY * (scaleY - 1), 0);
            var offset = rotate(rootRotation, -transX, -transY, transZ);
            centerShift.add(offset).mul(meshScale);
            return new Vector3f(position.x + centerShift.x, position.y + centerShift.y, position.z + centerShift.z);
        }

        private static org.joml.Vector3f rotate(Quat4f rotation, float x, float y, float z) {
            return new Quaternionf(rotation.x, rotation.y, rotation.z, rotation.w)
                    .transform(new org.joml.Vector3f(x, y, z));
        }

        private static float nonzero(float scale) {
            // PoseStack needs an invertible scale to transform the normals.
            return Math.copySign(Math.max(Math.abs(scale), 0.0001F), scale);
        }

        private static float finite(float value, float fallback) {
            if (!Float.isFinite(value)) {
                return fallback;
            }
            return value == 0.0F ? 0.0F : value;
        }
    }
}
