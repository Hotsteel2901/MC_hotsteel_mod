package com.hotsteel.lore;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.world.entity.player.Player;

/**
 * 「熔炉纪元编年史」— the 16-volume chronicle behind the Hot Steel Codex.
 * Covers the full arc from the first blast of crude steel to the Ancient
 * Forgeborn and across the portal into the Molten Realm.
 */
public final class Chronicle {

    private Chronicle() {}

    /** A single volume/chapter of the chronicle. */
    public record Chapter(String path, String titleKey, String subtitleKey, String bodyKey) {}

    public static final String[] CHAPTER_PATHS = {
        "chapter_1", "chapter_2", "chapter_3", "chapter_4",
        "chapter_5", "chapter_6", "chapter_7", "chapter_8", "chapter_9", "chapter_10",
        "chapter_11", "chapter_12", "chapter_13", "chapter_14", "chapter_15", "last_bell_complete"
    };

    public static final List<Chapter> CHAPTERS = List.of(
        chapter("chapter_1"),
        chapter("chapter_2"),
        chapter("chapter_3"),
        chapter("chapter_4"),
        chapter("chapter_5"),
        chapter("chapter_6"),
        chapter("chapter_7"),
        chapter("chapter_8"),
        chapter("chapter_9"),
        chapter("chapter_10"),
        chapter("chapter_11"),
        chapter("chapter_12"),
        chapter("chapter_13"),
        chapter("chapter_14"),
        chapter("chapter_15"),
        chapter("last_bell_complete"));

    private static Chapter chapter(String path) {
        return new Chapter(path,
            "hotsteel.chronicle." + path + ".title",
            "hotsteel.chronicle." + path + ".subtitle",
            "hotsteel.chronicle." + path + ".body");
    }

    private static Consumer<Player> screenOpener = player -> {};

    public static void setScreenOpener(Consumer<Player> opener) {
        screenOpener = opener;
    }

    public static void openScreen(Player player) {
        if (!player.level().isClientSide) {
            return;
        }
        screenOpener.accept(player);
    }
}
