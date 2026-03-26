package com.ombremoon.playingcards.capabilities;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ReferenceData {
    private final Set<UUID> references = new HashSet<>();

    public void add(UUID uuid) {
        references.add(uuid);
    }

    public void remove(UUID uuid) {
        references.remove(uuid);
    }

    public Set<UUID> getAll() {
        return references;
    }

    public void clear() {
        references.clear();
    }
}
