package me.pxct.molehuntspeedrun.util;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;

public final class Teams {
    public static final String HIDE_NAMETAG = "MolehuntHideTag";

    private Teams() {}

    public static PlayerTeam ensureHideNameTag(MinecraftServer server) {
        Scoreboard scoreboard = server.getScoreboard();
        PlayerTeam team = scoreboard.getPlayerTeam(HIDE_NAMETAG);
        if (team == null) {
            team = scoreboard.addPlayerTeam(HIDE_NAMETAG);
            team.setNameTagVisibility(Team.Visibility.NEVER);
            team.setAllowFriendlyFire(true);
            team.setSeeFriendlyInvisibles(false);
        }
        return team;
    }

    public static void addPlayer(MinecraftServer server, ServerPlayer player) {
        PlayerTeam team = ensureHideNameTag(server);
        server.getScoreboard().addPlayerToTeam(player.getScoreboardName(), team);
    }
}
