package me.pxct.molehuntspeedrun.listener;

import me.pxct.molehuntspeedrun.MolehuntSpeedrun;
import me.pxct.molehuntspeedrun.util.Names;
import me.pxct.molehuntspeedrun.util.TabList;
import me.pxct.molehuntspeedrun.util.Titles;
import me.pxct.molehuntspeedrun.util.WaypointGate;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

public final class DeathHandler {
    private DeathHandler() {}

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, damage) -> {
            if (!(entity instanceof ServerPlayer player)) return true;

            ServerLevel level = player.level();
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_DEATH, SoundSource.PLAYERS, 1.0F, 1.0F);

            player.setGameMode(GameType.SPECTATOR);
            player.setHealth(player.getMaxHealth());
            player.removeAllEffects();

            Titles.show(player,
                    Component.literal("You died!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
                    Component.empty(), 10, 70, 20);

            Vec3 loc = player.position();
            Inventory inv = player.getInventory();
            int totalSlots = inv.getContainerSize();
            double power = 0.2D;
            for (int i = 0; i < totalSlots; i++) {
                ItemStack stack = inv.getItem(i);
                if (stack.isEmpty()) continue;
                ItemEntity drop = new ItemEntity(level, loc.x, loc.y, loc.z, stack.copy());
                double xVel = -power + (Math.random() * (power * 2));
                double zVel = -power + (Math.random() * (power * 2));
                drop.setDeltaMovement(xVel, 0.3D, zVel);
                drop.setDefaultPickUpDelay();
                level.addFreshEntity(drop);
            }
            inv.clearContent();

            MolehuntSpeedrun mod = MolehuntSpeedrun.get();
            boolean wasMole = mod.state().isMole(player.getUUID());
            mod.state().removeMole(player.getUUID());
            Names.refresh(player);

            MinecraftServer server = level.getServer();
            if (wasMole && mod.state().isActive()) {
                TabList.clearFor(player, server);
            }
            if (mod.state().isActive()) WaypointGate.refreshPlayer(player);
            Component msg = Component.literal("[Mole Chat]: ").withStyle(ChatFormatting.RED)
                    .append(Component.literal(player.getGameProfile().name() + " has died!").withStyle(ChatFormatting.WHITE));
            for (ServerPlayer other : server.getPlayerList().getPlayers()) {
                if (mod.state().isMole(other.getUUID()) || (wasMole && other == player)) {
                    other.sendSystemMessage(msg);
                }
            }

            return false;
        });
    }
}
