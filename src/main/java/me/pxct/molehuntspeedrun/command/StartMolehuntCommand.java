package me.pxct.molehuntspeedrun.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.pxct.molehuntspeedrun.MolehuntConfig;
import me.pxct.molehuntspeedrun.MolehuntSpeedrun;
import me.pxct.molehuntspeedrun.GameState;
import me.pxct.molehuntspeedrun.TimerTask;
import me.pxct.molehuntspeedrun.util.Names;
import me.pxct.molehuntspeedrun.util.Spread;
import me.pxct.molehuntspeedrun.util.TabList;
import me.pxct.molehuntspeedrun.util.Titles;
import me.pxct.molehuntspeedrun.util.WaypointGate;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.GameType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public final class StartMolehuntCommand {
    private static final Random RANDOM = new Random();

    private StartMolehuntCommand() {}

    public static int execute(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer caller = ctx.getSource().getPlayerOrException();
        ServerLevel main = caller.level();
        MinecraftServer server = main.getServer();
        if (server == null) return 0;

        MolehuntSpeedrun mod = MolehuntSpeedrun.get();
        MolehuntConfig cfg = mod.config();
        GameState state = mod.state();

        state.setMainWorldKey(main.dimension());

        server.setDifficulty(Difficulty.HARD, true);

        for (ServerLevel level : server.getAllLevels()) {
            level.getGameRules().set(GameRules.SHOW_ADVANCEMENT_MESSAGES, false, server);
            level.getGameRules().set(GameRules.SHOW_DEATH_MESSAGES, false, server);
            level.getGameRules().set(GameRules.ADVANCE_WEATHER, false, server);
            level.getGameRules().set(GameRules.SPAWN_PHANTOMS, false, server);
            level.getGameRules().set(GameRules.KEEP_INVENTORY, true, server);

            level.getWorldBorder().setCenter(0.0, 0.0);
            level.getWorldBorder().setSize(cfg.borderSize);
        }

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            Inventory inv = p.getInventory();
            inv.add(new ItemStack(Items.COOKED_BEEF, 64));
            p.setGameMode(GameType.SURVIVAL);
        }

        broadcast(server, Component.literal("Starting Molehunt Speedrun in 15 seconds.").withStyle(ChatFormatting.RED));

        mod.scheduler().scheduleAfter(300L, () -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (p.gameMode.getGameModeForPlayer() != GameType.SPECTATOR) Spread.spread(p, main, cfg.spreadDistance);
            }
            mod.scheduler().scheduleAfter(240L, () -> {
                int min = Math.max(1, cfg.minMoles);
                int max = Math.max(min, cfg.maxMoles);
                int target = RANDOM.nextInt(max - min + 1) + min;
                List<ServerPlayer> pool = new ArrayList<>(server.getPlayerList().getPlayers());
                Collections.shuffle(pool, RANDOM);
                int chosen = Math.min(target, pool.size());
                for (int i = 0; i < chosen; i++) {
                    ServerPlayer chosenPlayer = pool.get(i);
                    state.addMole(chosenPlayer.getUUID());
                    Names.refresh(chosenPlayer);
                }
                Component youAre = Component.literal("You are...").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD);
                for (ServerPlayer p : server.getPlayerList().getPlayers()) Titles.show(p, youAre, Component.empty(), 10, 70, 20);

                mod.scheduler().scheduleAfter(100L, () -> {
                    Component moleTitle = Component.literal("The Mole.").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
                    Component notMole = Component.literal("NOT The Mole.").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD);
                    for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                        Component title = state.isMole(p.getUUID()) ? moleTitle : notMole;
                        Titles.show(p, title, Component.empty(), 10, 70, 20);
                    }

                    mod.scheduler().scheduleAfter(80L, () -> {
                        if (state.getMoles().size() > 1) {
                            String moleText = formatMoleList(server, state.getMoles());
                            Component msg = Component.literal("Moles:" + moleText).withStyle(ChatFormatting.RED);
                            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                                if (state.isMole(p.getUUID())) p.sendSystemMessage(msg);
                            }
                        }
                        mod.state().start();
                        if (mod.timerTask() == null) mod.setTimerTask(new TimerTask(cfg.preTime * 60));
                        WaypointGate.refreshAll(server);
                        TabList.clearForNonMoles(server);
                    });
                });
            });
        });

        return Command.SINGLE_SUCCESS;
    }

    private static String formatMoleList(MinecraftServer server, Set<UUID> moles) {
        List<String> names = new ArrayList<>();
        for (UUID id : moles) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null) names.add(p.getGameProfile().name());
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            if (i < names.size() - 1) sb.append(" ").append(names.get(i)).append(",");
            else sb.append(" and ").append(names.get(i)).append(".");
        }
        return sb.toString();
    }

    private static void broadcast(MinecraftServer server, Component msg) {
        server.getPlayerList().broadcastSystemMessage(msg, false);
    }
}
