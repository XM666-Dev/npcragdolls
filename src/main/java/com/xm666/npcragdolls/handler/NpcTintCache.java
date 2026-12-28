package com.xm666.npcragdolls.handler;

import net.minecraft.client.multiplayer.ClientLevel;
import noppes.npcs.entity.EntityNPCInterface;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class NpcTintCache {
    private static final Map<ClientLevel, Map<Integer, Integer>> TINTS = new WeakHashMap<>();

    public static void capture(EntityNPCInterface npc) {
        if (npc.level() instanceof ClientLevel level) {
            TINTS.computeIfAbsent(level, ignored -> new HashMap<>())
                    .put(npc.getId(), ModelHandler.usesDisplayedRenderer(npc) ? 0xFFFFFF : npc.display.getTint());
        }
    }

    public static int get(ClientLevel level, int entityId) {
        Map<Integer, Integer> tints = TINTS.get(level);
        return tints == null ? 0xFFFFFF : tints.getOrDefault(entityId, 0xFFFFFF);
    }
}
