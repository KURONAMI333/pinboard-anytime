package com.kuronami.pinboard_anytime.block;

import com.kuronami.pinboard_anytime.Config;
import com.kuronami.pinboard_anytime.Note;
import com.kuronami.pinboard_anytime.registry.PABlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PinboardBlockEntity extends BlockEntity {
    private final List<Note> notes = new ArrayList<>();

    public PinboardBlockEntity(BlockPos pos, BlockState state) {
        super(PABlockEntities.PINBOARD.get(), pos, state);
    }

    public List<Note> getNotes() {
        return Collections.unmodifiableList(notes);
    }

    public boolean addNote(Note note) {
        int cap = Config.MAX_NOTES_PER_BOARD.get();
        if (notes.size() >= cap) {
            return false;
        }
        notes.add(note);
        setChanged();
        onContentsChanged();
        return true;
    }

    /** Returns the note with this id, or null. */
    @Nullable
    public Note findById(java.util.UUID id) {
        for (Note n : notes) {
            if (n.id().equals(id)) {
                return n;
            }
        }
        return null;
    }

    public boolean removeById(java.util.UUID id) {
        boolean removed = notes.removeIf(n -> n.id().equals(id));
        if (removed) {
            setChanged();
            onContentsChanged();
        }
        return removed;
    }

    /** After a server-side note change: update the FILL stage, sync to clients, poke comparators. */
    private void onContentsChanged() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        if (state.hasProperty(PinboardBlock.FILL)) {
            int stage = fillStage();
            if (state.getValue(PinboardBlock.FILL) != stage) {
                level.setBlock(worldPosition, state.setValue(PinboardBlock.FILL, stage), 3);
            }
        }
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    private int fillStage() {
        int count = notes.size();
        if (count == 0) {
            return 0;
        }
        int cap = Config.MAX_NOTES_PER_BOARD.get();
        return count <= cap / 2 ? 1 : 2;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag list = new ListTag();
        for (Note n : notes) {
            list.add(n.save());
        }
        tag.put("notes", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        notes.clear();
        ListTag list = tag.getList("notes", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            notes.add(Note.load(list.getCompound(i)));
        }
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
