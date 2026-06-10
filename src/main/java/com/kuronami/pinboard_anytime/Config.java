package com.kuronami.pinboard_anytime;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue MAX_NOTES_PER_BOARD = BUILDER
            .comment("Maximum number of notes a single (local) pinboard can hold.")
            .defineInRange("maxNotesPerBoard", 16, 1, 256);

    public static final ModConfigSpec.IntValue MAX_NOTES_ENDER_BOARD = BUILDER
            .comment("Maximum number of notes the server-wide ender pinboard pool can hold.")
            .defineInRange("maxNotesEnderBoard", 64, 1, 1024);

    public static final ModConfigSpec.IntValue MAX_NOTES_PER_PLAYER_ENDER = BUILDER
            .comment("Maximum notes one player may have on the ender pinboard at once (0 = unlimited).")
            .defineInRange("maxNotesPerPlayerEnder", 8, 0, 256);

    public static final ModConfigSpec.IntValue MAX_TITLE_LENGTH = BUILDER
            .comment("Maximum length of a note's title, in characters.")
            .defineInRange("maxTitleLength", 64, 1, 256);

    public static final ModConfigSpec.IntValue MAX_BODY_LENGTH = BUILDER
            .comment("Maximum length of a note's body, in characters.")
            .defineInRange("maxBodyLength", 512, 1, 4096);

    public static final ModConfigSpec.BooleanValue RESTRICT_DELETE_LOCAL = BUILDER
            .comment("If true, only the note's author or an operator (level >= 2) may delete a note on a local pinboard.")
            .define("restrictDeleteLocal", false);

    public static final ModConfigSpec.BooleanValue RESTRICT_DELETE_ENDER = BUILDER
            .comment("If true, only the note's author or an operator (level >= 2) may delete a note on the ender pinboard.")
            .define("restrictDeleteEnder", true);

    public static final ModConfigSpec.BooleanValue LOGIN_NOTIFY = BUILDER
            .comment("If true, players are told on login how many new ender pinboard notes await them.")
            .define("loginNotify", true);

    static final ModConfigSpec SPEC = BUILDER.build();
}
