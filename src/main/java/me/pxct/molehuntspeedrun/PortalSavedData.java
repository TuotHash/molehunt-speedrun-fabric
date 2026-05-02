package me.pxct.molehuntspeedrun;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.Optional;

public final class PortalSavedData extends SavedData {
    public static final Codec<PortalSavedData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Entry.CODEC.optionalFieldOf("entry").forGetter(d -> Optional.ofNullable(d.entry))
    ).apply(i, PortalSavedData::new));

    public static final SavedDataType<PortalSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(MolehuntSpeedrun.MOD_ID, "portal"),
            PortalSavedData::new,
            CODEC,
            DataFixTypes.SAVED_DATA_COMMAND_STORAGE
    );

    private Entry entry;

    public PortalSavedData() {
        this.entry = null;
    }

    private PortalSavedData(Optional<Entry> e) {
        this.entry = e.orElse(null);
    }

    public Entry entry() { return entry; }

    public void setEntry(Entry e) {
        this.entry = e;
        setDirty();
    }

    public void clear() {
        this.entry = null;
        setDirty();
    }

    public record Entry(BlockPos center, int missingFrameIdx, long fillDueGameTime, long openDueGameTime, boolean filled, boolean opened) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("center").forGetter(Entry::center),
                Codec.INT.fieldOf("missing_frame_idx").forGetter(Entry::missingFrameIdx),
                Codec.LONG.fieldOf("fill_due_game_time").forGetter(Entry::fillDueGameTime),
                Codec.LONG.fieldOf("open_due_game_time").forGetter(Entry::openDueGameTime),
                Codec.BOOL.fieldOf("filled").forGetter(Entry::filled),
                Codec.BOOL.fieldOf("opened").forGetter(Entry::opened)
        ).apply(i, Entry::new));

        public Entry withFilled() {
            return new Entry(center, missingFrameIdx, fillDueGameTime, openDueGameTime, true, opened);
        }

        public Entry withOpened() {
            return new Entry(center, missingFrameIdx, fillDueGameTime, openDueGameTime, filled, true);
        }
    }
}
