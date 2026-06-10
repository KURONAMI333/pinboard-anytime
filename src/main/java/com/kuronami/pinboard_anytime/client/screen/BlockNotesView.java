package com.kuronami.pinboard_anytime.client.screen;

import com.kuronami.pinboard_anytime.Config;
import com.kuronami.pinboard_anytime.Note;
import com.kuronami.pinboard_anytime.block.PinboardBlockEntity;
import com.kuronami.pinboard_anytime.network.AddNotePayload;
import com.kuronami.pinboard_anytime.network.DeleteNotePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Backs a {@code PinboardScreen} with notes stored on a specific {@code PinboardBlockEntity}. */
public final class BlockNotesView implements NotesView {
    private final BlockPos pos;

    public BlockNotesView(BlockPos pos) {
        this.pos = pos;
    }

    @Override
    public Component title() {
        return Component.translatable("screen.pinboard_anytime.title");
    }

    @Override
    public List<Note> getNotes() {
        Level level = Minecraft.getInstance().level;
        if (level != null && level.getBlockEntity(pos) instanceof PinboardBlockEntity be) {
            return be.getNotes();
        }
        return Collections.emptyList();
    }

    @Override
    public void requestAdd(String title, String body, boolean attachLocation) {
        PacketDistributor.sendToServer(new AddNotePayload(pos, title, body, attachLocation));
    }

    @Override
    public void requestDelete(UUID noteId) {
        PacketDistributor.sendToServer(new DeleteNotePayload(pos, noteId));
    }

    @Override
    public boolean canDelete(Note note) {
        return ClientPerms.canDelete(note, Config.RESTRICT_DELETE_LOCAL.get());
    }

    @Override
    public int maxNotes() {
        return Config.MAX_NOTES_PER_BOARD.get();
    }
}
