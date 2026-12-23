package net.tiew.operationWild.client;

import net.tiew.operationWild.networking.packets.to_client.SyncExpeditionCrewPacket;
import net.tiew.operationWild.networking.packets.to_client.SyncStoryQuestsPacket;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import net.tiew.operationWild.team.OWArenaFighter;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public final class OWClientStoryQuests {

    public enum State { LOCKED, AVAILABLE, UNLOCKED, ACTIVE, COMPLETED }

    private static SyncStoryQuestsPacket data = new SyncStoryQuestsPacket(List.of(), List.of(), Optional.empty());

    private static @Nullable SyncExpeditionCrewPacket crew;

    private OWClientStoryQuests() {
    }

    public static void receive(SyncStoryQuestsPacket packet) {
        data = packet;
    }

    public static void receiveCrew(SyncExpeditionCrewPacket packet) {
        crew = packet;
    }

    public static void forgetCrew() {
        crew = null;
    }

    public static @Nullable List<OWArenaFighter> crewFor(OWStoryQuest quest) {
        return crew != null && crew.quest() == quest ? crew.candidates() : null;
    }

    public static @Nullable SyncStoryQuestsPacket.Active active() {
        return data.active().orElse(null);
    }

    public static boolean isCompleted(OWStoryQuest quest) {
        return data.completed().contains(quest);
    }

    public static State state(OWStoryQuest quest) {
        SyncStoryQuestsPacket.Active active = active();
        if (active != null && active.quest() == quest) return State.ACTIVE;
        if (isCompleted(quest)) return State.COMPLETED;
        OWStoryQuest previous = quest.previous();
        if (previous != null && !isCompleted(previous)) return State.LOCKED;
        return data.unlocked().contains(quest) ? State.UNLOCKED : State.AVAILABLE;
    }
}
