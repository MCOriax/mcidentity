package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Proves the published skill {@code skills/profession-configure} fits the loader and the EXP actions.
 */
class ProfessionSkillTest {

    private static final Path SKILL = Path.of("../skills/profession-configure");
    private static final Pattern YAML_BLOCK = Pattern.compile("^( *)```yaml\\n(.*?)^\\1```$",
        Pattern.MULTILINE | Pattern.DOTALL);
    private static final Pattern REWARD = Pattern.compile("\\d+(~\\d+)?");
    /** How the skill names what comes from another plugin. */
    private static final String OTHER_PLUGIN = "myplugin_";

    private static List<Path> pages() throws IOException {
        try (Stream<Path> files = Files.list(SKILL)) {
            return files.filter(file -> file.toString().endsWith(".md")).sorted().toList();
        }
    }

    private static Set<String> actions() {
        return Arrays.stream(ExpAction.class.getDeclaredFields())
            .filter(field -> Modifier.isPublic(field.getModifiers()) && field.getType() == String.class)
            .map(field -> assertDoesNotThrow(() -> (String) field.get(null)))
            .collect(Collectors.toSet());
    }

    @Test
    void everyExampleLoadsAndUsesActionsThatExist() throws IOException {
        Set<String> actions = actions();
        Set<String> codes = new HashSet<>();
        for (Path page : pages()) {
            Matcher block = YAML_BLOCK.matcher(Files.readString(page));
            while (block.find()) {
                String yaml = block.group(2);
                YamlConfiguration content = new YamlConfiguration();
                assertDoesNotThrow(() -> content.loadFromString(yaml.indent(-block.group(1).length())), () -> page + ":\n" + yaml);
                ProfessionDefinition profession = assertDoesNotThrow(
                    () -> ProfessionConfigLoader.read("part", content), () -> page + ":\n" + yaml);

                if (yaml.contains("system_code:")) {
                    assertTrue(codes.add(profession.code()), "used twice: " + profession.code());
                }
                profession.expActions().forEach((action, reward) -> {
                    assertTrue(actions.contains(action) || action.startsWith(OTHER_PLUGIN),
                        () -> page + ": unknown action " + action);
                    Stream<?> rewards = reward instanceof Map<?, ?> map ? map.values().stream() : Stream.of(reward);
                    assertTrue(rewards.allMatch(value -> REWARD.matcher(value.toString()).matches()),
                        () -> page + ": invalid reward " + action + " " + reward);
                });
            }
        }
        assertFalse(codes.isEmpty());
    }

    @Test
    void everyActionIsDescribedAndInTheLargeExample() throws IOException {
        String described = Files.readString(SKILL.resolve("exp-actions.md"));
        String examples = Files.readString(SKILL.resolve("examples.md"));
        String large = examples.substring(examples.indexOf("## Everything"));
        Set<String> actions = actions();

        assertEquals(List.of(), actions.stream().filter(action -> !described.contains("`" + action + "`")).toList());
        assertEquals(List.of(), actions.stream().filter(action -> !large.contains("\n" + action + ":")).toList());
        for (String page : List.of("SKILL.md", "exp-actions.md")) {
            assertTrue(Files.readString(SKILL.resolve(page)).contains(actions.size() + " actions"),
                page + " names a different number of actions than " + actions.size());
        }
    }
}
