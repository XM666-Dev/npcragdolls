package com.xm666.npcragdolls.handler;

import javax.vecmath.Vector3f;

public record NpcPhysicsScale(float factor, Vector3f origin, NpcPartTransforms parts) {
    private static final ThreadLocal<NpcPhysicsScale> ACTIVE = new ThreadLocal<>();

    public static NpcPhysicsScale current() {
        return ACTIVE.get();
    }

    public void run(Runnable build) {
        NpcPhysicsScale previous = ACTIVE.get();
        ACTIVE.set(this);
        try {
            build.run();
        } finally {
            if (previous == null) {
                ACTIVE.remove();
            } else {
                ACTIVE.set(previous);
            }
        }
    }

    public void scalePosition(Vector3f position, float multiplier) {
        position.sub(origin);
        position.scaleAdd(multiplier, origin);
    }
}
