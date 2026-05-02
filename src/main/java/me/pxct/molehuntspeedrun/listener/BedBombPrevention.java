package me.pxct.molehuntspeedrun.listener;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class BedBombPrevention {
    private BedBombPrevention() {}

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClientSide()) return InteractionResult.PASS;
            BlockState state = world.getBlockState(hitResult.getBlockPos());
            if (!state.is(BlockTags.BEDS)) return InteractionResult.PASS;
            if (world.dimension() == Level.OVERWORLD) return InteractionResult.PASS;
            player.sendSystemMessage(Component.literal("No bed bombing >:3").withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        });
    }
}
