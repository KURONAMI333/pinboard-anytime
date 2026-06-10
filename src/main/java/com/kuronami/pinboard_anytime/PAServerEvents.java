package com.kuronami.pinboard_anytime;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Server-side game events. Tells players about unseen ender pinboard notes on login. */
@EventBusSubscriber(modid = PinboardAnytime.MODID)
public final class PAServerEvents {

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!Config.LOGIN_NOTIFY.get()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        MinecraftServer server = sp.server;
        if (server == null) {
            return;
        }
        int newCount = SharedNotesData.get(server).countNewFor(sp.getUUID());
        if (newCount > 0) {
            sp.sendSystemMessage(Component.translatable("pinboard_anytime.msg.login_new_notes", newCount));
        }
    }

    private PAServerEvents() {}
}
