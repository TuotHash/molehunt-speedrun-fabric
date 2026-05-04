package me.pxct.molehuntspeedrun;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class GameState {
    private final Set<UUID> moles = new HashSet<>();
    private ResourceKey<Level> mainWorldKey;
    private boolean active = false;

    public Set<UUID> getMoles() { return moles; }
    public boolean isMole(UUID id) { return moles.contains(id); }
    public void addMole(UUID id) { moles.add(id); }
    public void clearMoles() { moles.clear(); }
    public void removeMole(UUID id) { moles.remove(id); }

    public boolean isActive() { return active; }
    public void start() { active = true; }
    public void stop() { active = false; }

    public ResourceKey<Level> getMainWorldKey() { return mainWorldKey; }
    public void setMainWorldKey(ResourceKey<Level> key) { mainWorldKey = key; }
}
