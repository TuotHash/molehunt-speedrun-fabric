package me.pxct.molehuntspeedrun;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.GameType;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public class TrackerManager {
    private static final int TRACKER_FOV = 120;
    private static final int BAR_SIZE = 20;

    private static final TextColor IRIS_COLOR = TextColor.fromRgb(0xFFFFFF);
    private static final TextColor NATIVE_COLOR = TextColor.fromRgb(0x4E5C24);

    private static final String GLYPH_BAR_START = "";
    private static final String GLYPH_BAR_MID = "";
    private static final String GLYPH_BAR_END = "";
    private static final String GLYPH_BAR_CENTER_PX = "";
    private static final String GLYPH_GREEN_MARKER = "";
    private static final String GLYPH_GREEN_MARKER_LEFT = "";
    private static final String GLYPH_GREEN_MARKER_RIGHT = "";
    private static final String GLYPH_RED_MARKER = "";
    private static final String GLYPH_RED_MARKER_LEFT = "";
    private static final String GLYPH_RED_MARKER_RIGHT = "";
    private static final String GLYPH_ADVANCE_1PX = "";
    private static final String GLYPH_RETREAT_1PX = "";
    private static final String FIVE_PX_BACK = GLYPH_RETREAT_1PX.repeat(5);

    private final Map<UUID, ServerBossEvent> bars = new HashMap<>();
    private boolean active = false;

    public boolean isActive() { return active; }

    public void start() { active = true; }

    public void stop() {
        active = false;
        for (ServerBossEvent bar : bars.values()) bar.removeAllPlayers();
        bars.clear();
    }

    public void removePlayer(ServerPlayer player) {
        ServerBossEvent bar = bars.remove(player.getUUID());
        if (bar != null) bar.removeAllPlayers();
    }

    public void tick(MinecraftServer server) {
        if (!active) return;

        GameState state = MolehuntSpeedrun.get().state();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!state.isMole(p.getUUID())) continue;

            ServerBossEvent bar = bars.computeIfAbsent(p.getUUID(), id -> {
                ServerBossEvent b = new ServerBossEvent(UUID.randomUUID(), Component.empty(), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
                b.setProgress(1.0F);
                return b;
            });
            if (!bar.getPlayers().contains(p)) bar.addPlayer(p);

            TreeMap<Integer, Boolean> markers = new TreeMap<>();
            for (ServerPlayer point : server.getPlayerList().getPlayers()) {
                if (point == p) continue;
                if (point.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) continue;
                if (!point.level().dimension().equals(p.level().dimension())) continue;

                boolean mole = state.isMole(point.getUUID());

                double xDist = point.getX() - p.getX();
                double zDist = point.getZ() - p.getZ();
                double angle = -Math.toDegrees(Math.atan2(xDist, zDist));
                angle = (angle + 360) % 360;

                double yaw = p.getYRot();
                yaw = (yaw + 360) % 360;

                float angleDiff = (float) ((angle - yaw + 540) % 360 - 180);

                int location;
                if (angleDiff >= (float) TRACKER_FOV / 2) location = BAR_SIZE * 9 + 2;
                else if (angleDiff <= (float) -TRACKER_FOV / 2) location = 0;
                else location = Math.round((0.5f + (angleDiff / TRACKER_FOV)) * (BAR_SIZE * 9 + 2));

                location = Math.max(location, 3);
                location = Math.min(location, BAR_SIZE * 9);

                markers.put(location, mole);
            }

            bar.setName(generateBar(markers));
        }
    }

    private Component generateBar(TreeMap<Integer, Boolean> markers) {
        Style baseStyle = Style.EMPTY.withColor(MolehuntSpeedrun.get().config().irisMode ? IRIS_COLOR : NATIVE_COLOR);
        MutableComponent root = Component.empty().withStyle(baseStyle);

        for (int i = 0; i < BAR_SIZE; i++) {
            if (i == 0) root.append(Component.literal(GLYPH_BAR_START));
            else if (i == BAR_SIZE - 1) root.append(Component.literal(GLYPH_BAR_END));
            else root.append(Component.literal(GLYPH_BAR_MID));

            root.append(Component.literal(GLYPH_RETREAT_1PX));

            if (i == BAR_SIZE / 2) {
                root.append(Component.literal(GLYPH_BAR_CENTER_PX));
                root.append(Component.literal(GLYPH_RETREAT_1PX));
            }
        }

        root.append(Component.literal(GLYPH_RETREAT_1PX.repeat((BAR_SIZE * 9) + 2)));

        int position = 0;
        for (Map.Entry<Integer, Boolean> point : markers.entrySet()) {
            while (position != point.getKey()) {
                position++;
                root.append(Component.literal(GLYPH_ADVANCE_1PX + GLYPH_RETREAT_1PX));
            }
            String style;
            if (position == 3 || position == 4) style = "left";
            else if (position == BAR_SIZE * 9 || position == BAR_SIZE * 9 - 1) style = "right";
            else style = "normal";
            insertMarker(root, point.getValue(), style);
        }

        for (; position < BAR_SIZE * 9 + 2; position++) {
            root.append(Component.literal(GLYPH_ADVANCE_1PX + GLYPH_RETREAT_1PX));
        }

        return root;
    }

    private void insertMarker(MutableComponent input, boolean mole, String style) {
        input.append(Component.literal(FIVE_PX_BACK));
        String glyph;
        if (mole) {
            glyph = switch (style) {
                case "left" -> GLYPH_RED_MARKER_LEFT;
                case "right" -> GLYPH_RED_MARKER_RIGHT;
                default -> GLYPH_RED_MARKER;
            };
        } else {
            glyph = switch (style) {
                case "left" -> GLYPH_GREEN_MARKER_LEFT;
                case "right" -> GLYPH_GREEN_MARKER_RIGHT;
                default -> GLYPH_GREEN_MARKER;
            };
        }
        input.append(Component.literal(glyph));
        input.append(Component.literal(FIVE_PX_BACK));
    }
}
