package net.tiew.operationWild.note;

import net.minecraft.network.chat.Component;

import java.util.List;

public record OWNote(String id, String title, String author, String date, String text, List<String> spawns) {

    OWNote signedLike(OWNote original) {
        return author.isEmpty() ? new OWNote(id, title, original.author, date, text, spawns) : this;
    }

    public Component heading() {
        return Component.literal(title);
    }

    public Component writer() {
        return author.isEmpty() ? Component.translatable("ow.note.unknown_author") : Component.literal(author);
    }

    public Component byline() {
        Component writer = author.isEmpty() ? writer() : Component.translatable("book.byAuthor", author);
        return date.isEmpty() ? writer : Component.empty().append(writer).append(", " + date);
    }

    public Component body() {
        return Component.literal(text);
    }
}
