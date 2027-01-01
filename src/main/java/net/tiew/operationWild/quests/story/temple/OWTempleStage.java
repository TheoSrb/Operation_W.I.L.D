package net.tiew.operationWild.quests.story.temple;

import net.tiew.operationWild.quests.story.OWStoryChapter;

import java.util.Locale;

public enum OWTempleStage {
    REACH_TEMPLE(OWStoryChapter.TRAIL),
    INSPECT_DOOR(OWStoryChapter.TRAIL),
    FIND_CAMP(OWStoryChapter.TRAIL),
    MEET_COLLECTOR(OWStoryChapter.TRAIL),
    TRACK_TIGER(OWStoryChapter.TRAIL),
    SLAY_TIGER(OWStoryChapter.TRAIL),
    RETURN_TO_COLLECTOR(OWStoryChapter.TRAIL),
    OPEN_DOOR(OWStoryChapter.TRAIL),
    CROSS_CORRIDOR(OWStoryChapter.EXPLORATION),
    LIGHT_TORCHES(OWStoryChapter.ENIGMA),
    ENTER_SANCTUM(OWStoryChapter.ENIGMA),
    TAKE_TEAR(OWStoryChapter.BOSS),
    ESCAPE(OWStoryChapter.BOSS),
    ENDING(OWStoryChapter.BOSS);

    private static final OWTempleStage[] VALUES = values();

    private final OWStoryChapter chapter;

    OWTempleStage(OWStoryChapter chapter) {
        this.chapter = chapter;
    }

    public OWStoryChapter chapter() {
        return chapter;
    }

    public boolean before(OWTempleStage other) {
        return ordinal() < other.ordinal();
    }

    public OWTempleStage next() {
        return VALUES[Math.min(VALUES.length - 1, ordinal() + 1)];
    }

    public String key() {
        return "owquests.temple.objective." + name().toLowerCase(Locale.ROOT);
    }

    static OWTempleStage byName(String name) {
        for (OWTempleStage stage : VALUES) {
            if (stage.name().equals(name)) return stage;
        }
        return REACH_TEMPLE;
    }
}
