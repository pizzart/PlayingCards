package com.ombremoon.playingcards.util;

import com.ombremoon.playingcards.capabilities.ReferenceProvider;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;

public class ReferenceUtil {
    public static void addReference(Entity target, Entity ref) {
        if (target.level().isClientSide) return;

        target.getCapability(ReferenceProvider.CAP).ifPresent(cap -> {
            cap.add(ref.getUUID());
        });
    }

    public static void removeReference(Entity target, Entity ref) {
        if (target.level().isClientSide) return;

        target.getCapability(ReferenceProvider.CAP).ifPresent(cap -> {
            cap.remove(ref.getUUID());
        });
    }

    public static List<Entity> getReferencing(ServerLevel level, Entity target) {
        List<Entity> result = new ArrayList<>();

        target.getCapability(ReferenceProvider.CAP).ifPresent(cap -> {
            for (var uuid : cap.getAll()) {
                Entity e = level.getEntity(uuid);
                if (e != null) {
                    result.add(e);
                }
            }
        });

        return result;
    }

    public static void removeAllReferencing(ServerLevel level, Entity target) {
        for (Entity e : getReferencing(level, target)) {
            e.discard();
        }
    }
}
