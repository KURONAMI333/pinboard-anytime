package com.kuronami.pinboard_anytime.network;

import com.kuronami.pinboard_anytime.PinboardAnytime;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/** Client -> server: delete the note with {@code noteId} from the server-wide ender pinboard pool. */
public record DeleteEnderNotePayload(UUID noteId) implements CustomPacketPayload {
    public static final Type<DeleteEnderNotePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(PinboardAnytime.MODID, "delete_ender_note"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DeleteEnderNotePayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, DeleteEnderNotePayload::noteId,
                    DeleteEnderNotePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
