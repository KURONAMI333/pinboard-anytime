package com.kuronami.pinboard_anytime;

import com.kuronami.pinboard_anytime.client.screen.BlockNotesView;
import com.kuronami.pinboard_anytime.client.screen.PinboardScreen;
import com.kuronami.pinboard_anytime.client.screen.SharedNotesView;
import com.kuronami.pinboard_anytime.network.PANetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = PinboardAnytime.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = PinboardAnytime.MODID, value = Dist.CLIENT)
public class PinboardAnytimeClient {

    public PinboardAnytimeClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Per-block pinboard: server tells client which BlockPos to read from.
        PANetwork.ClientHandlerHolder.HANDLER =
                pos -> Minecraft.getInstance().setScreen(new PinboardScreen(new BlockNotesView(pos)));

        // Server-shared ender pinboard: server pushes the current note list, client opens the screen.
        PANetwork.ClientHandlerHolder.ENDER_HANDLER = notes -> {
            SharedNotesView.CACHED = notes;
            Minecraft.getInstance().setScreen(new PinboardScreen(new SharedNotesView()));
        };

        // Mid-session sync from the server. Just refresh the cached list; the open screen
        // re-reads it on the next render tick.
        PANetwork.ClientHandlerHolder.ENDER_SYNC_HANDLER = notes -> {
            SharedNotesView.CACHED = notes;
            Screen current = Minecraft.getInstance().screen;
            if (current instanceof PinboardScreen ps && ps.source() instanceof SharedNotesView) {
                ps.refreshNotes();
            }
        };
    }
}
