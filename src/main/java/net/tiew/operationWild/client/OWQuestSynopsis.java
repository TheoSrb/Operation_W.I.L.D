package net.tiew.operationWild.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.note.OWNotes;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.stream.Stream;

public final class OWQuestSynopsis {

    private static final Logger LOGGER = LogUtils.getLogger();

    private OWQuestSynopsis() {
    }

    public static Component of(OWStoryQuest quest) {
        String language = Minecraft.getInstance().getLanguageManager().getSelected();
        return Stream.of(language, language.split("_")[0]).map(folder -> read(folder, quest)).flatMap(Optional::stream)
                .findFirst().<Component>map(Component::literal).orElseGet(quest::description);
    }

    private static Optional<String> read(String folder, OWStoryQuest quest) {
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID,
                "quests/" + folder + "/" + quest.getSerializedName() + ".txt");
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(file);
        if (resource.isEmpty()) return Optional.empty();
        try (InputStream stream = resource.get().open()) {
            return Optional.of(OWNotes.decode(stream.readAllBytes()).replace("\uFEFF", "").replace("\r", "").strip())
                    .filter(text -> !text.isEmpty());
        } catch (IOException exception) {
            LOGGER.error("Unreadable synopsis {}", file, exception);
            return Optional.empty();
        }
    }
}
