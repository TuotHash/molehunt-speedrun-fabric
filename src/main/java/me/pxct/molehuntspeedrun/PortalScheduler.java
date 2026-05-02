package me.pxct.molehuntspeedrun;

import me.pxct.molehuntspeedrun.command.PortalCommand;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.util.List;

public final class PortalScheduler {
    private PortalScheduler() {}

    public static void tick(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            PortalSavedData data = level.getDataStorage().get(PortalSavedData.TYPE);
            if (data == null) continue;
            PortalSavedData.Entry entry = data.entry();
            if (entry == null || entry.opened()) continue;

            long now = level.getGameTime();
            List<PortalCommand.FramePos> frames = PortalCommand.buildFrames(entry.center());

            if (!entry.filled() && now >= entry.fillDueGameTime()) {
                PortalCommand.FramePos missing = frames.get(entry.missingFrameIdx());
                PortalCommand.placeFrame(level, missing, false);
                entry = entry.withFilled();
                data.setEntry(entry);
            }

            if (!entry.opened() && now >= entry.openDueGameTime()) {
                for (PortalCommand.FramePos fp : frames) {
                    PortalCommand.placeFrame(level, fp, true);
                }
                PortalCommand.openPortalInterior(level, entry.center());
                data.setEntry(entry.withOpened());
            }
        }
    }
}
