package com.thelongtravail.config.storage;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.toml.TomlWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ConfigDraft {
    public record Field(List<String> path, ModConfigSpec.ValueSpec rule) {
        public String name() {
            return String.join(".", path);
        }
    }

    private final ManagedConfig owner;
    private final byte[] opened;
    private final CommentedConfig original;
    private final List<Field> fields = new ArrayList<>();
    private final Map<Field, Object> edits = new HashMap<>();

    ConfigDraft(ManagedConfig owner, byte[] opened) {
        this.owner = owner;
        this.opened = opened;
        original = ConfigFileIO.parse(opened);
        collect(owner.definition().getSpec(), List.of());
        fields.sort(Comparator.comparing(Field::name));
    }

    private void collect(UnmodifiableConfig section, List<String> parent) {
        for (var entry : section.entrySet()) {
            var path = new ArrayList<>(parent);
            path.add(entry.getKey());
            if (entry.getValue() instanceof UnmodifiableConfig child) collect(child, path);
            else if (entry.getValue() instanceof ModConfigSpec.ValueSpec rule)
                fields.add(new Field(List.copyOf(path), rule));
        }
    }

    public List<Field> fields() {
        return Collections.unmodifiableList(fields);
    }

    private Object originalValue(Field field) {
        return original.getOrElse(field.path(), field.rule().getDefault());
    }

    public String text(Field field) {
        return format(edits.getOrDefault(field, originalValue(field)));
    }

    public static String format(Object value) {
        var one = CommentedConfig.inMemory();
        one.set("value", value instanceof Enum<?> e ? e.name() : value);
        var writer = new TomlWriter();
        writer.setWriteTableInlinePredicate(table -> true);
        writer.setIndentArrayElementsPredicate(list -> !list.isEmpty());
        String encoded = writer.writeToString(one);
        return encoded.substring(encoded.indexOf('=') + 1).strip();
    }

    public void edit(Field field, String text) {
        var parsed = ConfigFileIO.parse(("value = " + text).getBytes(StandardCharsets.UTF_8));
        Object value = parsed.get("value");
        if (parsed.size() != 1 || value == null || !field.rule().test(value))
            throw new IllegalArgumentException(field.name());
        if (Objects.equals(originalValue(field), value)) edits.remove(field);
        else edits.put(field, value);
    }

    public void save() throws IOException {
        if (edits.isEmpty()) return;
        var candidate = ConfigFileIO.parse(opened);
        edits.forEach((field, value) -> candidate.set(field.path(), value));
        owner.saveDraft(opened, candidate);
        edits.clear();
    }
}
