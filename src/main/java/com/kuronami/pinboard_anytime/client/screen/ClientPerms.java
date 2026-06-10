package com.kuronami.pinboard_anytime.client.screen;

import com.kuronami.pinboard_anytime.Note;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Client-side delete-permission prediction, mirroring the server's check in PANetwork. */
final class ClientPerms {
    static boolean canDelete(Note note, boolean restrict) {
        if (!restrict) {
            return true;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        return note.authorUuid().equals(player.getUUID()) || player.hasPermissions(2);
    }

    private ClientPerms() {}
}
