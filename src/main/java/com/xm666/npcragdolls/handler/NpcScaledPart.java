package com.xm666.npcragdolls.handler;

import com.raiiiden.ragdollified.RagdollTransform;

public final class NpcScaledPart extends RagdollTransform {
    public final NpcPartTransforms.Part part;

    public NpcScaledPart(RagdollTransform transform, NpcPartTransforms.Part part) {
        super(transform.partId, transform.position, transform.rotation);
        this.part = part;
    }
}
