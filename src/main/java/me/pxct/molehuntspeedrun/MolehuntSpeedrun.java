package me.pxct.molehuntspeedrun;

import me.pxct.molehuntspeedrun.command.MolehuntCommands;
import me.pxct.molehuntspeedrun.listener.BedBombPrevention;
import me.pxct.molehuntspeedrun.listener.ConnectionListener;
import me.pxct.molehuntspeedrun.listener.DeathHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MolehuntSpeedrun implements ModInitializer {
    public static final String MOD_ID = "molehunt_speedrun";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static MolehuntSpeedrun instance;

    private MolehuntConfig config;
    private GameState state;
    private TrackerManager trackerManager;
    private TickScheduler scheduler;
    private TimerTask timerTask;
    private MinecraftServer server;

    public static MolehuntSpeedrun get() { return instance; }

    public MolehuntConfig config() { return config; }
    public GameState state() { return state; }
    public TrackerManager tracker() { return trackerManager; }
    public TickScheduler scheduler() { return scheduler; }
    public MinecraftServer server() { return server; }

    public TimerTask timerTask() { return timerTask; }
    public void setTimerTask(TimerTask t) { this.timerTask = t; }

    @Override
    public void onInitialize() {
        instance = this;
        config = MolehuntConfig.load();
        state = new GameState();
        scheduler = new TickScheduler();
        trackerManager = new TrackerManager();

        ServerLifecycleEvents.SERVER_STARTED.register(s -> this.server = s);
        ServerLifecycleEvents.SERVER_STOPPING.register(s -> {
            trackerManager.stop();
            scheduler.clear();
            timerTask = null;
        });

        ServerTickEvents.END_SERVER_TICK.register(s -> {
            scheduler.tick();
            trackerManager.tick(s);
            PortalScheduler.tick(s);
            if (timerTask != null) {
                timerTask.tick(s);
                if (timerTask.isFinished()) timerTask = null;
            }
        });

        MolehuntCommands.register();
        BedBombPrevention.register();
        ConnectionListener.register();
        DeathHandler.register();

        LOGGER.info("Molehunt Speedrun loaded");
    }
}
