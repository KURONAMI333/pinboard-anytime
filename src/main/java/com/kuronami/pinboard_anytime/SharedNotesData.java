package com.kuronami.pinboard_anytime;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Server-wide pool of notes shared across every Ender Pinboard block. Persisted as
 * {@code SavedData} in the overworld dimension's data storage.
 */
public class SharedNotesData extends SavedData {

    public static final String DATA_NAME = PinboardAnytime.MODID + "_shared_notes";

    private final List<Note> notes = new ArrayList<>();
    /** Last time (epoch millis) each player viewed the ender board, for login new-note counts. */
    private final Map<UUID, Long> lastSeen = new HashMap<>();

    public static Factory<SharedNotesData> factory() {
        return new Factory<>(SharedNotesData::new, SharedNotesData::load);
    }

    /** Get-or-create the singleton instance. Always backed by the overworld's data storage. */
    public static SharedNotesData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(factory(), DATA_NAME);
    }

    public List<Note> getNotes() {
        return Collections.unmodifiableList(notes);
    }

    public boolean addNote(Note note) {
        if (notes.size() >= Config.MAX_NOTES_ENDER_BOARD.get()) {
            return false;
        }
        notes.add(note);
        setDirty();
        return true;
    }

    public int countByAuthor(UUID author) {
        int c = 0;
        for (Note n : notes) {
            if (n.authorUuid().equals(author)) {
                c++;
            }
        }
        return c;
    }

    @Nullable
    public Note findById(UUID id) {
        for (Note n : notes) {
            if (n.id().equals(id)) {
                return n;
            }
        }
        return null;
    }

    public boolean removeById(UUID id) {
        boolean removed = notes.removeIf(n -> n.id().equals(id));
        if (removed) {
            setDirty();
        }
        return removed;
    }

    /** Record that this player has now seen the board (resets their new-note count). */
    public void markSeen(UUID player, long now) {
        lastSeen.put(player, now);
        setDirty();
    }

    /** How many notes are newer than the player's last view (and not their own). */
    public int countNewFor(UUID player) {
        long since = lastSeen.getOrDefault(player, 0L);
        int c = 0;
        for (Note n : notes) {
            if (n.timestamp() > since && !n.authorUuid().equals(player)) {
                c++;
            }
        }
        return c;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (Note n : notes) {
            list.add(n.save());
        }
        tag.put("notes", list);

        ListTag seen = new ListTag();
        for (Map.Entry<UUID, Long> e : lastSeen.entrySet()) {
            CompoundTag t = new CompoundTag();
            t.putUUID("player", e.getKey());
            t.putLong("at", e.getValue());
            seen.add(t);
        }
        tag.put("lastSeen", seen);
        return tag;
    }

    public static SharedNotesData load(CompoundTag tag, HolderLookup.Provider provider) {
        SharedNotesData data = new SharedNotesData();
        ListTag list = tag.getList("notes", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            data.notes.add(Note.load(list.getCompound(i)));
        }
        ListTag seen = tag.getList("lastSeen", Tag.TAG_COMPOUND);
        for (int i = 0; i < seen.size(); i++) {
            CompoundTag t = seen.getCompound(i);
            if (t.hasUUID("player")) {
                data.lastSeen.put(t.getUUID("player"), t.getLong("at"));
            }
        }
        return data;
    }
}
