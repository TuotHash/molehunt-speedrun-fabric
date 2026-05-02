package me.pxct.molehuntspeedrun.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import me.pxct.molehuntspeedrun.MolehuntSpeedrun;
import me.pxct.molehuntspeedrun.TimerTask;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public final class StartTimerCommand {
    private StartTimerCommand() {}

    public static int execute(CommandContext<CommandSourceStack> ctx) {
        MolehuntSpeedrun mod = MolehuntSpeedrun.get();
        if (mod.timerTask() != null) {
            ctx.getSource().sendFailure(Component.literal("Timer already running.").withStyle(ChatFormatting.RED));
            return 0;
        }
        mod.setTimerTask(new TimerTask(mod.config().preTime * 60));
        return Command.SINGLE_SUCCESS;
    }
}
