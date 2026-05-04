package me.pxct.molehuntspeedrun.mixin;

import me.pxct.molehuntspeedrun.MolehuntSpeedrun;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.world.waypoints.WaypointTransmitter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerWaypointManager.class)
public abstract class ServerWaypointManagerMixin {

    @Inject(method = "createConnection", at = @At("HEAD"), cancellable = true)
    private void molehunt$gateLocatorBar(ServerPlayer receiver, WaypointTransmitter transmitter, CallbackInfo ci) {
        MolehuntSpeedrun mod = MolehuntSpeedrun.get();
        if (mod == null || !mod.state().isActive()) return;
        if (mod.state().isMole(receiver.getUUID())) return;
        ci.cancel();
    }
}
