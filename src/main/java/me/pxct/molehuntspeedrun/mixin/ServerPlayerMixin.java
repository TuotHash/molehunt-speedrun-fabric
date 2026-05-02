package me.pxct.molehuntspeedrun.mixin;

import me.pxct.molehuntspeedrun.MolehuntSpeedrun;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "getTabListDisplayName", at = @At("HEAD"), cancellable = true)
    private void molehunt$colorTabName(CallbackInfoReturnable<Component> cir) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        MolehuntSpeedrun mod = MolehuntSpeedrun.get();
        if (mod == null) return;

        String name = self.getGameProfile().name();
        if (mod.state().isMole(self.getUUID())) {
            cir.setReturnValue(Component.literal(name).withStyle(ChatFormatting.RED));
        } else if (self.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
            cir.setReturnValue(Component.literal(name).withStyle(ChatFormatting.GRAY));
        }
    }
}
