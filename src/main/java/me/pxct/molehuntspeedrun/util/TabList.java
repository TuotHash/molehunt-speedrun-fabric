package me.pxct.molehuntspeedrun.util;

import me.pxct.molehuntspeedrun.MolehuntSpeedrun;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class TabList {
    private TabList() {}

    public static void clearFor(ServerPlayer recipient, MinecraftServer server) {
        List<UUID> ids = new ArrayList<>();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) ids.add(p.getUUID());
        if (ids.isEmpty()) return;
        recipient.connection.send(new ClientboundPlayerInfoRemovePacket(ids));
    }

    public static void clearForNonMoles(MinecraftServer server) {
        MolehuntSpeedrun mod = MolehuntSpeedrun.get();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (mod.state().isMole(p.getUUID())) continue;
            clearFor(p, server);
        }
    }

    public static void repopulateAll(MinecraftServer server) {
        List<ServerPlayer> all = new ArrayList<>(server.getPlayerList().getPlayers());
        if (all.isEmpty()) return;
        ClientboundPlayerInfoUpdatePacket packet = ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(all);
        for (ServerPlayer p : all) p.connection.send(packet);
    }
}
