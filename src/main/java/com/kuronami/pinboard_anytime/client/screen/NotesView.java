package com.kuronami.pinboard_anytime.client.screen;

import com.kuronami.pinboard_anytime.Note;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

/**
 * Abstraction over where a {@code PinboardScreen} sources its notes and where it sends mutations.
 * Lets the same screen back the local-per-block pinboard and the server-shared ender pinboard
 * without duplicating render code.
 */
public interface NotesView {
    /** Title shown at the top of the screen. */
    Component title();

    /** Snapshot of currently-known notes. May return the same list reference across calls. */
    List<Note> getNotes();

    /** Client asks the server to add a note, optionally stamping the player's current location. */
    void requestAdd(String title, String body, boolean attachLocation);

    /** Client asks the server to delete the note with this id. */
    void requestDelete(UUID noteId);

    /** Client-side prediction of whether the local player may delete this note (server re-checks). */
    boolean canDelete(Note note);

    /** Capacity of this board, for the "x / max" subtitle. */
    int maxNotes();
}
