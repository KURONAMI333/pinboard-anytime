package com.kuronami.pinboard_anytime;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.UUID;

/** A single message posted on a pinboard. */
public record Note(UUID id, String title, String body, String author, UUID authorUuid,
                   long timestamp, Optional<GlobalPos> location) {

    /** Build a fresh note: random id, current wall-clock timestamp. */
    public static Note create(String title, String body, String author, UUID authorUuid,
                              Optional<GlobalPos> location) {
        return new Note(UUID.randomUUID(), title, body, author, authorUuid,
                System.currentTimeMillis(), location);
    }

    // Hand-written codec: composite() tops out below seven fields, so we encode manually.
    public static final StreamCodec<RegistryFriendlyByteBuf, Note> STREAM_CODEC = StreamCodec.of(
            (buf, note) -> {
                buf.writeUUID(note.id);
                buf.writeUtf(note.title);
                buf.writeUtf(note.body);
                buf.writeUtf(note.author);
                buf.writeUUID(note.authorUuid);
                buf.writeVarLong(note.timestamp);
                buf.writeBoolean(note.location.isPresent());
                note.location.ifPresent(gp -> {
                    buf.writeUtf(gp.dimension().location().toString());
                    buf.writeLong(gp.pos().asLong());
                });
            },
            buf -> {
                UUID id = buf.readUUID();
                String title = buf.readUtf();
                String body = buf.readUtf();
                String author = buf.readUtf();
                UUID authorUuid = buf.readUUID();
                long timestamp = buf.readVarLong();
                Optional<GlobalPos> location = Optional.empty();
                if (buf.readBoolean()) {
                    ResourceKey<Level> dim = ResourceKey.create(
                            net.minecraft.core.registries.Registries.DIMENSION,
                            ResourceLocation.parse(buf.readUtf()));
                    location = Optional.of(GlobalPos.of(dim, BlockPos.of(buf.readLong())));
                }
                return new Note(id, title, body, author, authorUuid, timestamp, location);
            });

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("id", id);
        tag.putString("title", title);
        tag.putString("body", body);
        tag.putString("author", author);
        tag.putUUID("authorUuid", authorUuid);
        tag.putLong("timestamp", timestamp);
        location.ifPresent(gp -> {
            tag.putString("dim", gp.dimension().location().toString());
            tag.putLong("pos", gp.pos().asLong());
        });
        return tag;
    }

    public static Note load(CompoundTag tag) {
        UUID id = tag.hasUUID("id") ? tag.getUUID("id") : UUID.randomUUID();
        Optional<GlobalPos> location = Optional.empty();
        if (tag.contains("dim") && tag.contains("pos")) {
            ResourceKey<Level> dim = ResourceKey.create(
                    net.minecraft.core.registries.Registries.DIMENSION,
                    ResourceLocation.parse(tag.getString("dim")));
            location = Optional.of(GlobalPos.of(dim, BlockPos.of(tag.getLong("pos"))));
        }
        return new Note(
                id,
                tag.getString("title"),
                tag.getString("body"),
                tag.getString("author"),
                tag.getUUID("authorUuid"),
                tag.getLong("timestamp"),
                location
        );
    }
}
