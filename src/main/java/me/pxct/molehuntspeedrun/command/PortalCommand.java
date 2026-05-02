package me.pxct.molehuntspeedrun.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.pxct.molehuntspeedrun.PortalSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class PortalCommand {
    private static final Random RANDOM = new Random();
    public static final long FILL_FRAME_DELAY_TICKS = 60L * 60L * 20L;
    public static final long OPEN_PORTAL_DELAY_TICKS = 90L * 60L * 20L;

    private PortalCommand() {}

    public static int execute(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ServerLevel level = player.level();
        BlockPos center = player.blockPosition();

        List<FramePos> frames = buildFrames(center);
        int missingIdx = RANDOM.nextInt(frames.size());

        for (int i = 0; i < frames.size(); i++) {
            if (i == missingIdx) continue;
            placeFrame(level, frames.get(i), false);
        }

        long now = level.getGameTime();
        PortalSavedData.Entry entry = new PortalSavedData.Entry(
                center,
                missingIdx,
                now + FILL_FRAME_DELAY_TICKS,
                now + OPEN_PORTAL_DELAY_TICKS,
                false,
                false
        );
        level.getDataStorage().computeIfAbsent(PortalSavedData.TYPE).setEntry(entry);

        ctx.getSource().sendSuccess(() -> Component.literal("End portal placed (1 frame missing). Fills in 60m, opens in 90m.").withStyle(ChatFormatting.GREEN), true);
        return Command.SINGLE_SUCCESS;
    }

    public static List<FramePos> buildFrames(BlockPos center) {
        List<FramePos> frames = new ArrayList<>(12);
        for (int dx = -1; dx <= 1; dx++) frames.add(new FramePos(center.offset(dx, 0, -2), Direction.SOUTH));
        for (int dx = -1; dx <= 1; dx++) frames.add(new FramePos(center.offset(dx, 0, 2), Direction.NORTH));
        for (int dz = -1; dz <= 1; dz++) frames.add(new FramePos(center.offset(2, 0, dz), Direction.WEST));
        for (int dz = -1; dz <= 1; dz++) frames.add(new FramePos(center.offset(-2, 0, dz), Direction.EAST));
        return frames;
    }

    public static void placeFrame(ServerLevel level, FramePos fp, boolean withEye) {
        BlockState state = Blocks.END_PORTAL_FRAME.defaultBlockState()
                .setValue(EndPortalFrameBlock.FACING, fp.facing())
                .setValue(EndPortalFrameBlock.HAS_EYE, withEye);
        level.setBlock(fp.pos(), state, 3);
    }

    public static void openPortalInterior(ServerLevel level, BlockPos center) {
        BlockState portal = Blocks.END_PORTAL.defaultBlockState();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(center.offset(dx, 0, dz), portal, 3);
            }
        }
    }

    public record FramePos(BlockPos pos, Direction facing) {}
}
