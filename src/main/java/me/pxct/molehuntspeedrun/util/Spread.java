package me.pxct.molehuntspeedrun.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Set;

public final class Spread {
    private Spread() {}

    public static void spread(ServerPlayer player, ServerLevel level, double spreadDistance) {
        double cx = level.getWorldBorder().getCenterX();
        double cz = level.getWorldBorder().getCenterZ();

        double x;
        double z;
        int topY;
        int attempts = 0;
        while (true) {
            x = cx + (Math.random() * (spreadDistance - 4)) - (spreadDistance / 2.0);
            z = cz + (Math.random() * (spreadDistance - 4)) - (spreadDistance / 2.0);
            level.getChunk((int) x >> 4, (int) z >> 4);
            topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) x, (int) z) - 1;
            BlockState state = level.getBlockState(new BlockPos((int) x, topY, (int) z));
            if (state.blocksMotion() || state.is(Blocks.WATER)) break;
            if (++attempts > 200) break;
        }

        Vec3 oldPos = player.position();
        float yaw = (float) (Math.random() * 360.0 - 180.0);
        Set<Relative> noRelative = EnumSet.noneOf(Relative.class);
        player.teleportTo(level, x + 0.5, topY + 1, z + 0.5, noRelative, yaw, 0.0F, true);

        level.playSound(null, oldPos.x, oldPos.y, oldPos.z, SoundEvents.BREEZE_LAND, SoundSource.NEUTRAL, 500.0F, 0.9F);
        level.playSound(null, x + 0.5, topY + 1, z + 0.5, SoundEvents.BREEZE_LAND, SoundSource.NEUTRAL, 500.0F, 0.9F);
        level.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, oldPos.x, oldPos.y, oldPos.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, x + 0.5, topY + 1, z + 0.5, 1, 0.0, 0.0, 0.0, 0.0);
    }

    public static int spreadAllSurvivors(MinecraftServer server, ServerLevel level, double spreadDistance) {
        int count = 0;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (p.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) continue;
            spread(p, level, spreadDistance);
            count++;
        }
        return count;
    }
}
