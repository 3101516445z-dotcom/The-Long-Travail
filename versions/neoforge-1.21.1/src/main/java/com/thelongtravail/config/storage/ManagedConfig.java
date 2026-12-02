package com.thelongtravail.config.storage;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableCommentedConfig;
import com.thelongtravail.config.ConfigReloadCoordinator;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

final class ManagedConfig implements IConfigSpec {
    private final ModConfigSpec definition;
    private final Path root;
    private final Path path;
    private CommentedConfig active;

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
            if (!result.issues().isEmpty()) {
                if (!result.rejected()) {
                    ConfigRecovery.archive(root, path, original, result.issues());
                    ConfigFileIO.writeChecked(path, candidate, original);
                }
                for (String issue : result.issues()) ConfigProblems.report(path, issue);
            }
            boolean reloading = active != null;
            definition.acceptConfig(loaded);
            active = candidate;
            if (reloading) ConfigReloadCoordinator.onConfigReloading(definition);
        } catch (IOException failure) {
            throw new UncheckedIOException("Cannot load " + path, failure);
        }
    }
}
