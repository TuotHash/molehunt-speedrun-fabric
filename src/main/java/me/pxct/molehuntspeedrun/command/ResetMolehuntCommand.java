package me.pxct.molehuntspeedrun.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import me.pxct.molehuntspeedrun.MolehuntSpeedrun;
import me.pxct.molehuntspeedrun.util.Names;
import me.pxct.molehuntspeedrun.util.TabList;
import me.pxct.molehuntspeedrun.util.WaypointGate;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class ResetMolehuntCommand {
    private ResetMolehuntCommand() {}

    public static int execute(CommandContext<CommandSourceStack> ctx) {
        MinecraftServer server = ctx.getSource().getServer();
        MolehuntSpeedrun mod = MolehuntSpeedrun.get();

        mod.state().clearMoles();
        mod.state().stop();
        mod.scheduler().clear();
        mod.setTimerTask(null);
        WaypointGate.refreshAll(server);

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            Names.refresh(p);
        }
        TabList.repopulateAll(server);

        ctx.getSource().sendSuccess(() -> Component.literal("Successfully reset Molehunt Speedrun!").withStyle(ChatFormatting.GREEN), true);
        return Command.SINGLE_SUCCESS;
    }
}
