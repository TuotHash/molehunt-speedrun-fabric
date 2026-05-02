package me.pxct.molehuntspeedrun.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.pxct.molehuntspeedrun.MolehuntSpeedrun;
import me.pxct.molehuntspeedrun.util.Spread;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class SpreadPlayersCommand {
    private SpreadPlayersCommand() {}

    public static int execute(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer caller = ctx.getSource().getPlayerOrException();
        ServerLevel level = caller.level();
        MinecraftServer server = level.getServer();
        if (server == null) return 0;

        int distance = MolehuntSpeedrun.get().config().spreadDistance;
        int count = Spread.spreadAllSurvivors(server, level, distance);

        ctx.getSource().sendSuccess(() -> Component.literal("Spread " + count + " player(s).").withStyle(ChatFormatting.GREEN), true);
        return Command.SINGLE_SUCCESS;
    }
}
