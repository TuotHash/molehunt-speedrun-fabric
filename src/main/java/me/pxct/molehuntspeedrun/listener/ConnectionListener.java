package me.pxct.molehuntspeedrun.listener;

import me.pxct.molehuntspeedrun.MolehuntSpeedrun;
import me.pxct.molehuntspeedrun.util.Names;
import me.pxct.molehuntspeedrun.util.Teams;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public final class ConnectionListener {
    private ConnectionListener() {}

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.player;
            Teams.addPlayer(server, player);
            Names.refresh(player);
            player.setInvulnerable(false);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            MolehuntSpeedrun.get().tracker().removePlayer(handler.player);
        });
    }
}
