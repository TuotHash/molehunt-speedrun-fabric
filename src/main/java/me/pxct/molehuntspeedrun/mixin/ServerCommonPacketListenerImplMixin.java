package me.pxct.molehuntspeedrun.mixin;

import me.pxct.molehuntspeedrun.MolehuntSpeedrun;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerImplMixin {

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void molehunt$filterTabPackets(Packet<?> packet, CallbackInfo ci) {
        if (!(packet instanceof ClientboundPlayerInfoUpdatePacket || packet instanceof ClientboundPlayerInfoRemovePacket)) return;
        if (!((Object) this instanceof ServerGamePacketListenerImpl listener)) return;

        MolehuntSpeedrun mod = MolehuntSpeedrun.get();
        if (mod == null || !mod.tracker().isActive()) return;

        ServerPlayer recipient = listener.player;
        if (recipient == null) return;
        if (mod.state().isMole(recipient.getUUID())) return;

        ci.cancel();
    }
}
