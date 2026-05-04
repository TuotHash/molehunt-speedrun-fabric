package me.pxct.molehuntspeedrun.util;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.waypoints.ServerWaypointManager;

import java.util.ArrayList;
import java.util.List;

public final class WaypointGate {
    private WaypointGate() {}

    public static void refreshAll(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            ServerWaypointManager mgr = level.getWaypointManager();
            mgr.breakAllConnections();
            List<ServerPlayer> players = new ArrayList<>(level.players());
            for (ServerPlayer p : players) mgr.updatePlayer(p);
        }
    }

    public static void refreshPlayer(ServerPlayer player) {
        ServerWaypointManager mgr = player.level().getWaypointManager();
        mgr.removePlayer(player);
        mgr.addPlayer(player);
    }
}
