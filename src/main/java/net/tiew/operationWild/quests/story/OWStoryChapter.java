package net.tiew.operationWild.quests.story;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public enum OWStoryChapter {
    TRAIL, EXPLORATION, ENIGMA, BOSS;

    private static final OWStoryChapter[] VALUES = values();
    public static final int COUNT = VALUES.length;

    public static OWStoryChapter byIndex(int index) {
        return VALUES[Math.max(0, Math.min(COUNT - 1, index))];
    }

    public boolean isLast() {
        return ordinal() == COUNT - 1;
    }

    public Component label() {
        return Component.translatable("owquests.chapter." + name().toLowerCase(Locale.ROOT));
    }
}
