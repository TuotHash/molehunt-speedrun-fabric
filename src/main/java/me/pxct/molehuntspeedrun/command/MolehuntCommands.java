package me.pxct.molehuntspeedrun.command;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permissions;

public final class MolehuntCommands {
    private MolehuntCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            dispatcher.register(Commands.literal("molehunt")
                    .requires(s -> s.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .then(Commands.literal("start").executes(StartMolehuntCommand::execute))
                    .then(Commands.literal("reset").executes(ResetMolehuntCommand::execute))
                    .then(Commands.literal("starttimer").executes(StartTimerCommand::execute))
                    .then(Commands.literal("spreadplayers").executes(SpreadPlayersCommand::execute))
                    .then(Commands.literal("portal").executes(PortalCommand::execute)));
        });
    }
}
