package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.manuscript.OWFoundNote;
import net.tiew.operationWild.note.OWNote;
import net.tiew.operationWild.note.OWNotes;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

final class OWManuscriptNotesPage extends OWManuscriptChapter {

    private static final int SEARCH_Y = TOP + 17;
    private static final int SEARCH_H = 15;
    private static final int SEARCH_LENGTH = 28;
    private static final int LIST_Y = SEARCH_Y + SEARCH_H + 4;
    private static final int ROWS = 7;
    private static final int ROW_STEP = 24;
    private static final int ROW_H = 22;
    private static final int ROW_TEXT_X = 22;
    private static final int BYLINE_Y = TOP + 15;
    private static final int TEXT_Y = TOP + 30;
    private static final int TEXT_LINE = 8;
    private static final int TEXT_ROWS = 22;
    private static final int TEXT_MARGIN = 8;
    private static final int TEXT_W = PAGE_W - TEXT_MARGIN * 2;

    private record Entry(OWFoundNote found, OWNote note) {
    }

    private final OWManuscriptScroller list = scroller(LEFT, LIST_Y, PAGE_W, ROWS, ROW_STEP);
    private final OWManuscriptScroller text = scroller(RIGHT, TEXT_Y, PAGE_W, TEXT_ROWS, TEXT_LINE);
    private final OWManuscriptField search = new OWManuscriptField(LEFT, SEARCH_Y, PAGE_W, SEARCH_H, SEARCH_LENGTH, "");
    private List<Entry> entries = List.of();
    private List<Entry> shown = List.of();
    private @Nullable Entry opened;
    private int revision = -1;

    OWManuscriptNotesPage(OWManuscriptScreen book) {
        super(book);
        search.box().setResponder(title -> {
            filter();
            list.reveal(0);
        });
    }

    private void refresh() {
        if (revision == OWClientManuscript.revision()) return;
        revision = OWClientManuscript.revision();
        entries = OWClientManuscript.notes().stream().filter(found -> OWNotes.get(found.id()) != null)
                .map(found -> new Entry(found, OWNotes.get(found.id()))).toList();
        OWClientManuscript.notes().stream().map(OWFoundNote::id).filter(id -> OWNotes.get(id) == null).forEach(OWClientManuscript::markSeenNote);
        filter();
        Entry latest = entries.isEmpty() ? null : entries.getLast();
        show(entries.stream().filter(this::isOpened).findFirst().orElse(latest));
    }

    private void filter() {
        String title = plain(search.value().strip());
        shown = entries.stream().filter(entry -> plain(entry.note().title()).contains(title)).toList();
    }

    private static String plain(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }

    private boolean isOpened(Entry entry) {
        return opened != null && opened.found().id().equals(entry.found().id());
    }

    private int openedRow() {
        for (int i = 0; i < shown.size(); i++) {
            if (isOpened(shown.get(i))) return i;
        }
        return -1;
    }

    private void show(@Nullable Entry entry) {
        opened = entry;
        text.reveal(0);
        if (entry == null) return;
        if (openedRow() >= 0) list.reveal(openedRow());
        OWClientManuscript.markSeenNote(entry.found().id());
    }

    @Override
    void render(OWManuscriptCanvas canvas, float seconds) {
        refresh();
        canvas.title(OWManuscriptSection.NOTES.label(), LEFT + PAGE_W / 2.0F, TOP + 3, PAGE_W - 40, OWManuscriptCanvas.INK);
        if (entries.isEmpty()) {
            canvas.labelCentered(Component.translatable("ow.manuscript.notes.empty"), LEFT + PAGE_W / 2.0F, TOP + 100, PAGE_W - 20, OWManuscriptCanvas.INK_SOFT);
            return;
        }
        search.render(canvas, true);
        if (search.value().isEmpty() && !search.focused()) {
            canvas.label(Component.translatable("gui.recipebook.search_hint"), LEFT + 6, SEARCH_Y + 5, PAGE_W - 12, OWManuscriptCanvas.INK_FADED);
        }
        if (shown.isEmpty()) {
            canvas.labelCentered(Component.translatable("ow.manuscript.notes.no_match"), LEFT + PAGE_W / 2.0F, TOP + 100, PAGE_W - 20, OWManuscriptCanvas.INK_SOFT);
        }
        for (int i = list.first(shown.size()); i < list.last(shown.size()); i++) renderRow(canvas, i);
        list.bar(canvas, shown.size());
        if (opened != null) renderNote(canvas, opened.note());
    }

    private void renderRow(OWManuscriptCanvas canvas, int index) {
        Entry entry = shown.get(index);
        int y = list.rowY(index);
        int w = list.width(shown.size());
        canvas.cell(LEFT, y, w, ROW_H, canvas.over(LEFT, y, w, ROW_H), isOpened(entry));
        canvas.itemCentered(new ItemStack(OWItems.ADVENTURER_NOTE.get()), LEFT + 12, y + ROW_H / 2.0F, 16.0F);
        canvas.label(entry.note().heading(), LEFT + ROW_TEXT_X, y + 4, w - ROW_TEXT_X - 10, OWManuscriptCanvas.INK);
        Component day = Component.translatable("ow.manuscript.notes.day", entry.found().day());
        canvas.labelRight(day, LEFT + w - 4, y + 13, OWManuscriptCanvas.INK_SOFT);
        canvas.label(entry.note().writer(), LEFT + ROW_TEXT_X, y + 13, w - ROW_TEXT_X - 10 - canvas.labelWidth(day), OWManuscriptCanvas.INK_SOFT);
        if (OWClientManuscript.isNewNote(entry.found().id())) canvas.alert(LEFT + w - 6, y + 2);
    }

    private void renderNote(OWManuscriptCanvas canvas, OWNote note) {
        canvas.title(note.heading(), RIGHT + PAGE_W / 2.0F, TOP + 3, PAGE_W - 40, OWManuscriptCanvas.INK);
        canvas.labelCentered(note.byline(), RIGHT + PAGE_W / 2.0F, BYLINE_Y, PAGE_W - 20, OWManuscriptCanvas.INK_SOFT);
        List<FormattedCharSequence> lines = canvas.lines(note.body(), TEXT_W);
        for (int i = text.first(lines.size()); i < text.last(lines.size()); i++) {
            canvas.line(lines.get(i), RIGHT + TEXT_MARGIN, text.rowY(i), OWManuscriptCanvas.INK);
        }
        text.bar(canvas, lines.size());
    }

    private void choose(Entry entry) {
        if (isOpened(entry)) return;
        show(entry);
        book.clickSound();
    }

    @Override
    boolean click(double mouseX, double mouseY) {
        if (entries.isEmpty()) return false;
        if (search.click(mouseX, mouseY)) return true;
        for (int i = list.first(shown.size()); i < list.last(shown.size()); i++) {
            if (!inside(mouseX, mouseY, LEFT, list.rowY(i), list.width(shown.size()), ROW_H)) continue;
            choose(shown.get(i));
            return true;
        }
        return false;
    }

    @Override
    boolean arrow(int horizontal, int vertical) {
        int row = openedRow() + horizontal + vertical;
        if (row < 0 || row >= shown.size()) return false;
        choose(shown.get(row));
        return true;
    }

    @Override
    boolean key(int key, int scanCode, int modifiers) {
        if (!search.focused()) return false;
        if (key != GLFW.GLFW_KEY_ENTER && key != GLFW.GLFW_KEY_KP_ENTER) return search.key(key, scanCode, modifiers);
        search.box().setFocused(false);
        if (!shown.isEmpty()) choose(shown.getFirst());
        return true;
    }

    @Override
    boolean typed(char character, int modifiers) {
        return search.typed(character, modifiers);
    }

    @Override
    boolean typing() {
        return search.focused();
    }
}
