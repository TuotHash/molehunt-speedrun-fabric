package me.pxct.molehuntspeedrun;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public class TimerTask {
    private int totalSeconds;
    private int tickCounter = 0;
    private boolean finished = false;

    public TimerTask(int seconds) {
        this.totalSeconds = seconds;
    }

    public boolean isFinished() { return finished; }

    public void tick(MinecraftServer server) {
        if (finished) return;
        tickCounter++;
        if (tickCounter < 20) return;
        tickCounter = 0;
        totalSeconds--;

        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = (totalSeconds % 3600) % 60;
        String text = String.format("End portal accessible in: %02d:%02d:%02d", hours, minutes, seconds);

        Component msg = Component.literal(text).withStyle(ChatFormatting.GREEN);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            p.sendOverlayMessage(msg);
        }

        if (totalSeconds <= 0) {
            Component done = Component.literal("End portal accessible!").withStyle(ChatFormatting.GREEN);
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                p.sendSystemMessage(done);
                p.connection.send(new ClientboundSoundPacket(
                        SoundEvents.NOTE_BLOCK_PLING,
                        SoundSource.MASTER,
                        p.getX(), p.getY(), p.getZ(),
                        2.0F, 2.0F,
                        p.getRandom().nextLong()));
            }
            finished = true;
        }
    }
}
