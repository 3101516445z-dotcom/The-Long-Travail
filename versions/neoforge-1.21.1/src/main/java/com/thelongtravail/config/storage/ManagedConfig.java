package com.thelongtravail.config.storage;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableCommentedConfig;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.thelongtravail.config.ConfigReloadCoordinator;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ManagedConfig implements IConfigSpec {
    private final ModConfigSpec definition;
    private final Path root;
    private final Path path;
    private CommentedConfig active;
    private byte[] acceptedBytes;
    private boolean writable;

    public ModConfigSpec definition() {
        return definition;
    }

    public synchronized boolean update(java.util.function.Predicate<CommentedConfig> edit) {
        if (active == null || !writable) return false;
        try {
            byte[] disk = Files.readAllBytes(path);
            var next = ConfigFileIO.parse(disk);
            // Other presets can save through ModConfigSpec before this listener runs.
            if (!java.util.Arrays.equals(disk, acceptedBytes) && !next.equals(active)) return false;
            if (!edit.test(next)) return false;
            acceptedBytes = ConfigFileIO.writeChecked(path, next, disk);
            active.putAll(next);
            definition.afterReload();
            return true;
        } catch (ParsingException | IOException failure) {
            ConfigProblems.report(
                    path, "Cannot update optional mod presets: " + failure.getMessage());
            return false;
        }
    }

    private byte[] lastEditorWrite;

    public synchronized ConfigDraft openDraft() throws IOException {
        byte[] opened = Files.readAllBytes(path);
        if (active == null || !writable || !java.util.Arrays.equals(opened, acceptedBytes))
            throw new IOException("Configuration is not ready for editing: " + path);
        return new ConfigDraft(this, opened);
    }

    synchronized void saveDraft(byte[] opened, CommentedConfig candidate) throws IOException {
        if (active == null || !writable) throw new IOException("Configuration is read-only");
        ConfigRecovery.checkUnchanged(path, opened);
        var result = ConfigValidation.validate(candidate, definition, active);
        if (result.rejected() || !result.issues().isEmpty())
            throw new IllegalArgumentException(String.join("\n", result.issues()));
        acceptedBytes = ConfigFileIO.writeChecked(path, candidate, opened);
        lastEditorWrite = acceptedBytes;
        active.putAll(candidate);
        definition.afterReload();
        ConfigReloadCoordinator.onConfigReloading(definition);
    }

    ManagedConfig(ModConfigSpec definition, String file, Path root) throws IOException {
        this.definition = definition;
        this.root = root;
        this.path = root.resolve(file);
        ConfigRecovery.prepare(root, path, definition);
    }

    @Override
    public boolean isEmpty() {
        return definition.isEmpty();
    }

    @Override
    public void validateSpec(ModConfig config) {
        definition.validateSpec(config);
    }

    @Override
    public boolean isCorrect(UnmodifiableCommentedConfig candidate) {
        // 在 acceptConfig 中结合上一次有效值校验，避免加载器提前覆盖原文件。
        return true;
    }

    @Override
    public void correct(CommentedConfig config) {
        definition.correct(config);
    }

    @Override
    public synchronized void acceptConfig(ILoadedConfig loaded) {
        if (loaded == null) {
            active = null;
            definition.acceptConfig(null);
            return;
        }
        try {
            byte[] original = Files.readAllBytes(path);
            var candidate = loaded.config();
            var result = ConfigValidation.validate(candidate, definition, active);
            boolean presetAdded =
                    !result.rejected()
                            && com.thelongtravail.compat.attributeslib.AttributesLibEffectDefaults
                                    .apply(candidate);
            if (!result.issues().isEmpty()) {
                if (!result.rejected()) {
                    ConfigRecovery.archive(root, path, original, result.issues());
                    ConfigFileIO.writeChecked(path, candidate, original);
                }
                for (String issue : result.issues()) ConfigProblems.report(path, issue);
            }
            if (presetAdded && result.issues().isEmpty())
                ConfigFileIO.writeChecked(path, candidate, original);
            boolean reloading = active != null;
            definition.acceptConfig(loaded);
            active = candidate;
            writable = !result.rejected();
            acceptedBytes = Files.readAllBytes(path);
            boolean alreadyPublished = java.util.Arrays.equals(lastEditorWrite, acceptedBytes);
            lastEditorWrite = null;
            if (reloading && !alreadyPublished)
                ConfigReloadCoordinator.onConfigReloading(definition);
        } catch (IOException failure) {
            throw new UncheckedIOException("Cannot load " + path, failure);
        }
    }
}
