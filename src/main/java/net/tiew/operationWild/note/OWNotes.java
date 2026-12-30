package net.tiew.operationWild.note;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModList;
import net.tiew.operationWild.OperationWild;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class OWNotes {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String FOLDER = "notes";
    private static final String EXTENSION = ".txt";
    private static final String EVERY_LANGUAGE = "";
    private static final String WRITTEN_IN = "fr";
    private static final String SHARED_LANGUAGE = "en";
    private static final Pattern HEADER = Pattern.compile("^\\h*(titre|title|auteur|author|date|apparition|spawn)\\h*:\\h*(.*?)\\h*$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private static volatile @Nullable Map<String, Map<String, OWNote>> library;
    private static volatile String readerLanguage = EVERY_LANGUAGE;

    private OWNotes() {
    }

    public static void reload(String language) {
        readerLanguage = language;
        library = read();
    }

    public static Collection<OWNote> all() {
        return library().get(EVERY_LANGUAGE).values();
    }

    public static @Nullable OWNote get(@Nullable String id) {
        return get(id, readerLanguage);
    }

    public static @Nullable OWNote get(@Nullable String id, String language) {
        if (id == null) return null;
        OWNote original = library().get(EVERY_LANGUAGE).get(id);
        if (original == null || language.startsWith(WRITTEN_IN)) return original;
        return Stream.of(language, family(language), SHARED_LANGUAGE).map(folder -> library().getOrDefault(folder, Map.of()).get(id))
                .filter(Objects::nonNull).findFirst().map(translated -> translated.signedLike(original)).orElse(original);
    }

    private static String family(String language) {
        return language.split("_")[0];
    }

    private static Map<String, Map<String, OWNote>> library() {
        Map<String, Map<String, OWNote>> known = library;
        if (known == null) library = known = read();
        return known;
    }

    private static Map<String, Map<String, OWNote>> read() {
        Map<String, Map<String, OWNote>> found = new HashMap<>();
        found.put(EVERY_LANGUAGE, new TreeMap<>());
        Path root = ModList.get().getModFileById(OperationWild.MOD_ID).getFile().findResource("assets", OperationWild.MOD_ID, FOLDER);
        if (!Files.isDirectory(root)) return found;
        for (Path entry : list(root)) {
            if (!Files.isDirectory(entry)) {
                readNote(entry, found.get(EVERY_LANGUAGE));
                continue;
            }
            String folder = name(entry).toLowerCase(Locale.ROOT);
            Map<String, OWNote> notes = found.computeIfAbsent(folder.equals(WRITTEN_IN) ? EVERY_LANGUAGE : folder, language -> new TreeMap<>());
            list(entry).forEach(file -> readNote(file, notes));
        }
        return found;
    }

    private static List<Path> list(Path folder) {
        try (Stream<Path> files = Files.list(folder)) {
            return files.toList();
        } catch (IOException exception) {
            LOGGER.error("Unreadable note folder {}", folder, exception);
            return List.of();
        }
    }

    private static String name(Path path) {
        return path.getFileName().toString().replace("/", "");
    }

    private static void readNote(Path file, Map<String, OWNote> notes) {
        String name = name(file);
        if (!name.toLowerCase(Locale.ROOT).endsWith(EXTENSION)) return;
        String id = identify(name.substring(0, name.length() - EXTENSION.length()));
        try {
            if (notes.put(id, parse(id, decode(Files.readAllBytes(file)))) != null) LOGGER.warn("Two notes share the name {}", id);
        } catch (IOException exception) {
            LOGGER.error("Unreadable note {}", file, exception);
        }
    }

    static String identify(String fileName) {
        return Normalizer.normalize(fileName, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    }

    private static String decode(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException exception) {
            return new String(bytes, Charset.forName("windows-1252"));
        }
    }

    static OWNote parse(String id, String content) {
        List<String> lines = content.replace("\uFEFF", "").replace("\t", "    ").strip().lines().toList();
        String title = "";
        String author = "";
        String date = "";
        List<String> spawns = new ArrayList<>();
        int start = 0;
        for (; start < lines.size(); start++) {
            if (lines.get(start).isBlank()) continue;
            Matcher header = HEADER.matcher(lines.get(start));
            if (!header.matches()) break;
            switch (header.group(1).toLowerCase(Locale.ROOT)) {
                case "titre", "title" -> title = header.group(2);
                case "auteur", "author" -> author = header.group(2);
                case "apparition", "spawn" -> spawns.add(header.group(2));
                default -> date = header.group(2);
            }
        }
        if (title.isEmpty() && !id.isEmpty()) title = Character.toUpperCase(id.charAt(0)) + id.substring(1).replace('_', ' ');
        return new OWNote(id, title, author, date, String.join("\n", lines.subList(start, lines.size())).strip(), List.copyOf(spawns));
    }
}
