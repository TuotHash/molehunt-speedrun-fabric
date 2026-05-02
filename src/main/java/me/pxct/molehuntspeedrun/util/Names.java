package me.pxct.molehuntspeedrun.util;

import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class Names {
    private Names() {}

    public static void refresh(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        if (server == null) return;
        ClientboundPlayerInfoUpdatePacket packet =
                new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, player);
        for (ServerPlayer recipient : server.getPlayerList().getPlayers()) {
            recipient.connection.send(packet);
        }
    }
}
