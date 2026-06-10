package com.kuronami.pinboard_anytime.network;

import com.kuronami.pinboard_anytime.Config;
import com.kuronami.pinboard_anytime.Note;
import com.kuronami.pinboard_anytime.PinboardAnytime;
import com.kuronami.pinboard_anytime.SharedNotesData;
import com.kuronami.pinboard_anytime.block.PinboardBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = PinboardAnytime.MODID)
public final class PANetwork {

    private static final String PROTOCOL_VERSION = "1";

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        // ---- per-block pinboard ----
        registrar.playToClient(
                OpenPinboardScreenPayload.TYPE,
                OpenPinboardScreenPayload.STREAM_CODEC,
                PANetwork::handleOpenScreen);
        registrar.playToServer(
                AddNotePayload.TYPE,
                AddNotePayload.STREAM_CODEC,
                PANetwork::handleAddNote);
        registrar.playToServer(
                DeleteNotePayload.TYPE,
                DeleteNotePayload.STREAM_CODEC,
                PANetwork::handleDeleteNote);

        // ---- server-shared ender pinboard ----
        registrar.playToClient(
                OpenEnderPinboardScreenPayload.TYPE,
                OpenEnderPinboardScreenPayload.STREAM_CODEC,
                PANetwork::handleOpenEnderScreen);
        registrar.playToClient(
                SyncEnderNotesPayload.TYPE,
                SyncEnderNotesPayload.STREAM_CODEC,
                PANetwork::handleSyncEnderNotes);
        registrar.playToServer(
                AddEnderNotePayload.TYPE,
                AddEnderNotePayload.STREAM_CODEC,
                PANetwork::handleAddEnderNote);
        registrar.playToServer(
                DeleteEnderNotePayload.TYPE,
                DeleteEnderNotePayload.STREAM_CODEC,
                PANetwork::handleDeleteEnderNote);
    }

    // ===== per-block handlers =====

    private static void handleOpenScreen(OpenPinboardScreenPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientHandlerHolder.HANDLER.openScreen(payload.pos()));
    }

    private static void handleAddNote(AddNotePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp)) {
                return;
            }
            Level level = sp.level();
            BlockEntity be = level.getBlockEntity(payload.pos());
            if (!(be instanceof PinboardBlockEntity pb) || !withinReach(sp, payload.pos())) {
                return;
            }
            String title = clamp(payload.title(), Config.MAX_TITLE_LENGTH.get());
            String body  = clamp(payload.body(),  Config.MAX_BODY_LENGTH.get());
            if (title.isBlank() && body.isBlank()) {
                return;
            }
            Optional<GlobalPos> loc = payload.attachLocation()
                    ? Optional.of(GlobalPos.of(level.dimension(), sp.blockPosition()))
                    : Optional.empty();
            Note note = Note.create(title, body, sp.getGameProfile().getName(), sp.getUUID(), loc);
            if (!pb.addNote(note)) {
                actionbar(sp, "pinboard_anytime.msg.board_full");
                return;
            }
            playPut(level, payload.pos());
        });
    }

    private static void handleDeleteNote(DeleteNotePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp)) {
                return;
            }
            Level level = sp.level();
            BlockEntity be = level.getBlockEntity(payload.pos());
            if (!(be instanceof PinboardBlockEntity pb) || !withinReach(sp, payload.pos())) {
                return;
            }
            Note note = pb.findById(payload.noteId());
            if (note == null) {
                return;
            }
            if (!canDelete(sp, note, Config.RESTRICT_DELETE_LOCAL.get())) {
                actionbar(sp, "pinboard_anytime.msg.delete_denied");
                return;
            }
            if (pb.removeById(payload.noteId())) {
                playRemove(level, payload.pos());
            }
        });
    }

    // ===== ender handlers =====

    private static void handleOpenEnderScreen(OpenEnderPinboardScreenPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientHandlerHolder.ENDER_HANDLER.openEnderScreen(payload.notes()));
    }

    private static void handleSyncEnderNotes(SyncEnderNotesPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientHandlerHolder.ENDER_SYNC_HANDLER.acceptNotes(payload.notes()));
    }

    private static void handleAddEnderNote(AddEnderNotePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp)) {
                return;
            }
            MinecraftServer server = sp.server;
            if (server == null) return;
            SharedNotesData data = SharedNotesData.get(server);

            int perPlayer = Config.MAX_NOTES_PER_PLAYER_ENDER.get();
            if (perPlayer > 0 && data.countByAuthor(sp.getUUID()) >= perPlayer) {
                actionbar(sp, "pinboard_anytime.msg.player_limit");
                return;
            }
            String title = clamp(payload.title(), Config.MAX_TITLE_LENGTH.get());
            String body  = clamp(payload.body(),  Config.MAX_BODY_LENGTH.get());
            if (title.isBlank() && body.isBlank()) {
                return;
            }
            Optional<GlobalPos> loc = payload.attachLocation()
                    ? Optional.of(GlobalPos.of(sp.level().dimension(), sp.blockPosition()))
                    : Optional.empty();
            Note note = Note.create(title, body, sp.getGameProfile().getName(), sp.getUUID(), loc);
            if (!data.addNote(note)) {
                actionbar(sp, "pinboard_anytime.msg.board_full");
                return;
            }
            playPut(sp.level(), sp.blockPosition());
            broadcastEnderSync(server, data.getNotes());
        });
    }

    private static void handleDeleteEnderNote(DeleteEnderNotePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp)) {
                return;
            }
            MinecraftServer server = sp.server;
            if (server == null) return;
            SharedNotesData data = SharedNotesData.get(server);
            Note note = data.findById(payload.noteId());
            if (note == null) {
                return;
            }
            if (!canDelete(sp, note, Config.RESTRICT_DELETE_ENDER.get())) {
                actionbar(sp, "pinboard_anytime.msg.delete_denied");
                return;
            }
            if (data.removeById(payload.noteId())) {
                playRemove(sp.level(), sp.blockPosition());
                broadcastEnderSync(server, data.getNotes());
            }
        });
    }

    // ===== shared helpers =====

    private static void broadcastEnderSync(MinecraftServer server, List<Note> notes) {
        SyncEnderNotesPayload p = new SyncEnderNotesPayload(new ArrayList<>(notes));
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(player, p);
        }
    }

    private static boolean canDelete(ServerPlayer sp, Note note, boolean restrict) {
        return !restrict || note.authorUuid().equals(sp.getUUID()) || sp.hasPermissions(2);
    }

    private static void actionbar(ServerPlayer sp, String key) {
        sp.displayClientMessage(Component.translatable(key), true);
    }

    private static void playPut(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private static void playRemove(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private static boolean withinReach(ServerPlayer sp, BlockPos pos) {
        return sp.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    private static String clamp(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max);
    }

    /** Indirection so client-only classes aren't loaded on dedicated servers. */
    public static final class ClientHandlerHolder {
        public static volatile ClientOpenHandler HANDLER = pos -> {};
        public static volatile ClientEnderOpenHandler ENDER_HANDLER = notes -> {};
        public static volatile ClientEnderSyncHandler ENDER_SYNC_HANDLER = notes -> {};
    }

    @FunctionalInterface public interface ClientOpenHandler {
        void openScreen(BlockPos pos);
    }

    @FunctionalInterface public interface ClientEnderOpenHandler {
        void openEnderScreen(List<Note> notes);
    }

    @FunctionalInterface public interface ClientEnderSyncHandler {
        void acceptNotes(List<Note> notes);
    }

    private PANetwork() {}
}
