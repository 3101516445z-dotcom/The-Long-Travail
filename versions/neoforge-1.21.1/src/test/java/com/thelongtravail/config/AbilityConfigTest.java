package com.thelongtravail.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

public class AbilityConfigTest {
    public static void main(String[] args) {
        var spec = TravailConfig.SPECS.get("travail_abilities.toml");
        var defaults = CommentedConfig.inMemory();
        spec.correct(defaults);
        var toml = new StringWriter();
        new TomlWriter().write(defaults, toml);
        var config = new TomlParser().parse(toml.toString());
        var keys = new ArrayList<String>();
        require(config.size() == 6, "six themes");
        for (String theme : config.valueMap().keySet()) {
            for (String branch : List.of("malice", "witness")) {
                String section = theme + "." + branch;
                CommentedConfig abilities = config.get(section);
                require(abilities != null, section);
                for (String key : abilities.valueMap().keySet()) {
                    String path = section + "." + key;
                    require(Boolean.TRUE.equals(config.get(path)), path);
                    keys.add(path);
                }
            }
        }
        require(keys.size() == 49, "49 toggles");
        for (String changed : keys) {
            config.set(changed, false);
            require(spec.isCorrect(config), changed);
            for (String key : keys)
                require(Boolean.valueOf(!key.equals(changed)).equals(config.get(key)), key);
            config.set(changed, true);
        }
        System.out.println("ABILITY_CONFIG_PASS toggles=" + keys.size());
    }

    private static void require(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
}
