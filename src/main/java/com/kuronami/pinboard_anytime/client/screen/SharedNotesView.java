package com.kuronami.pinboard_anytime.client.screen;

import com.kuronami.pinboard_anytime.Config;
import com.kuronami.pinboard_anytime.Note;
import com.kuronami.pinboard_anytime.network.AddEnderNotePayload;
import com.kuronami.pinboard_anytime.network.DeleteEnderNotePayload;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Backs the server-shared ender pinboard. Notes are pushed from the server via
 * {@code SyncEnderNotesPayload}; this view reads from the static cache and writes
 * mutation requests directly to the server.
 */
public final class SharedNotesView implements NotesView {
    /** Latest server-sent notes. Set by the network handler on the client thread. */
    public static volatile List<Note> CACHED = Collections.emptyList();

    @Override
    public Component title() {
        return Component.translatable("screen.pinboard_anytime.ender_title");
    }

    @Override
    public List<Note> getNotes() {
        return CACHED;
    }

    @Override
    public void requestAdd(String title, String body, boolean attachLocation) {
        PacketDistributor.sendToServer(new AddEnderNotePayload(title, body, attachLocation));
    }

    @Override
    public void requestDelete(UUID noteId) {
        PacketDistributor.sendToServer(new DeleteEnderNotePayload(noteId));
    }

    @Override
    public boolean canDelete(Note note) {
        return ClientPerms.canDelete(note, Config.RESTRICT_DELETE_ENDER.get());
    }

    @Override
    public int maxNotes() {
        return Config.MAX_NOTES_ENDER_BOARD.get();
    }
}
