package com.kuronami.pinboard_anytime.network;

import com.kuronami.pinboard_anytime.PinboardAnytime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/** Client -> server: delete the note with {@code noteId} from the pinboard at {@code pos}. */
public record DeleteNotePayload(BlockPos pos, UUID noteId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DeleteNotePayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(PinboardAnytime.MODID, "delete_note"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DeleteNotePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, DeleteNotePayload::pos,
                    UUIDUtil.STREAM_CODEC, DeleteNotePayload::noteId,
                    DeleteNotePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
