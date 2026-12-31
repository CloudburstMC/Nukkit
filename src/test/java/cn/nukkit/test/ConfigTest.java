package cn.nukkit.test;

import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ConfigTest {

    @TempDir
    Path tempDir;

    @Test
    void booleanGetterUsesDefaultsForNonBooleanAndMissingValues() {
        Config config = new Config();
        config.set("settings.text", "invalid");
        config.set("settings.empty", null);

        assertTrue(config.getBoolean("settings.text", true));
        assertFalse(config.getBoolean("settings.empty", false));
        assertTrue(config.getBoolean("settings.missing", true));
    }

    @Test
    void booleanGetterUsesRecognizedPropertiesValues() throws IOException {
        Path file = tempDir.resolve("settings.properties");
        Files.writeString(file, "enabled=on\ndisabled=off\n");
        Config config = new Config(file.toFile());

        assertTrue(config.getBoolean("enabled", false));
        assertFalse(config.getBoolean("disabled", true));
    }

    @Test
    void listGettersUseDefaultsForNonListValues() {
        Config config = new Config();
        config.set("settings.text", "invalid");
        config.set("settings.empty", null);
        List<String> fallback = List.of("default");

        assertSame(fallback, config.getList("settings.text", fallback));
        assertSame(fallback, config.getList("settings.empty", fallback));
        assertNull(config.getList("settings.text"));
        assertEquals(List.of(), config.getStringList("settings.text"));
        assertEquals(List.of(), config.getIntegerList("settings.text"));
    }

    @Test
    void listGettersKeepExistingValuesAndConversions() {
        Config config = new Config();
        List<?> values = List.of("8", 13, true);
        config.set("values", values);

        assertSame(values, config.getList("values"));
        assertEquals(List.of("8", "13", "true"), config.getStringList("values"));
        assertEquals(List.of(8, 13), config.getIntegerList("values"));
    }

    @Test
    void numericGettersUseDefaultsForNonNumericValues() {
        Config config = new Config();
        config.set("settings.text", "invalid");
        config.set("settings.flag", true);
        config.set("settings.empty", null);

        assertEquals(7, config.getInt("settings.text", 7));
        assertEquals(8L, config.getLong("settings.flag", 8L));
        assertEquals(9.5, config.getDouble("settings.empty", 9.5));
        assertEquals(10, config.getInt("settings.missing", 10));
    }

    @Test
    void numericGettersStillConvertStoredNumbers() {
        Config config = new Config();
        config.set("settings.rate", 12.5);

        assertEquals(12, config.getInt("settings.rate"));
        assertEquals(12L, config.getLong("settings.rate"));
        assertEquals(12.5, config.getDouble("settings.rate"));
    }

    @Test
    void reportsReadFailureAndCanLoadAValidFileAfterward() throws IOException {
        Config config = new Config();
        Path directory = Files.createDirectory(tempDir.resolve("settings.json"));

        assertFalse(config.load(directory.toString()));
        assertFalse(config.isCorrect());

        Path file = tempDir.resolve("valid.json");
        Files.writeString(file, "{\"mode\":\"survival\"}");
        assertTrue(config.load(file.toString()));
        assertTrue(config.isCorrect());
        assertEquals("survival", config.getString("mode"));
    }

    @Test
    void createsAConfigWithOnlyARelativeFileName() throws IOException {
        Path file = Path.of("nukkit-config-test-" + UUID.randomUUID() + ".json");
        ConfigSection defaults = new ConfigSection();
        defaults.set("mode", "survival");

        try {
            assertTrue(new Config().load(file.toString(), Config.JSON, defaults));
            assertEquals("survival", new Config(file.toFile(), Config.JSON).getString("mode"));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void loadingAnotherPropertiesFileReplacesOldEntries() throws IOException {
        Path first = tempDir.resolve("first.properties");
        Path second = tempDir.resolve("second.properties");
        Files.writeString(first, "old-option=one\n");
        Files.writeString(second, "new-option=two\n");
        Config config = new Config(first.toFile());

        assertTrue(config.load(second.toString()));

        assertFalse(config.exists("old-option"));
        assertEquals("two", config.getString("new-option"));
    }

    @Test
    void loadingAnotherListFileReplacesOldEntries() throws IOException {
        Path first = tempDir.resolve("first.list");
        Path second = tempDir.resolve("second.list");
        Files.writeString(first, "Alex\n");
        Files.writeString(second, "Steve\n");
        Config config = new Config(first.toFile());

        assertTrue(config.load(second.toString()));

        assertFalse(config.exists("Alex"));
        assertTrue(config.exists("Steve"));
    }

    @Test
    void reportsWriteFailureAndCanSaveToAValidPathAfterward() {
        Config config = new Config(tempDir.resolve("original.json").toString(), Config.JSON);
        config.set("enabled", true);

        assertFalse(config.save(tempDir.toFile()));

        Path destination = tempDir.resolve("saved.json");
        assertTrue(config.save(destination.toFile()));
        assertTrue(new Config(destination.toString(), Config.JSON).getBoolean("enabled"));
    }

    @Test
    void scalarAndNullValuesAreNotSections() {
        Config config = new Config();
        config.set("settings.scalar", "survival");
        config.set("settings.empty", null);

        assertTrue(config.getSection("settings.scalar").isEmpty());
        assertTrue(config.getSection("settings.empty").isEmpty());
        assertTrue(config.getRootSection().getSections("settings.scalar").isEmpty());
        assertEquals("survival", config.getString("settings.scalar"));
    }

    @Test
    void returnsTheStoredSectionWhenThePathExists() {
        Config config = new Config();
        ConfigSection settings = new ConfigSection("mode", "survival");
        config.set("settings", settings);

        assertSame(settings, config.getSection("settings"));
    }

    @Test
    void reportsAnInputStreamReadFailure() {
        Config config = new Config(Config.JSON);

        assertFalse(config.load(failingInputStream()));
        assertFalse(config.isCorrect());
    }

    @Test
    void returnsNullWhenFluentStreamLoadCannotRead() {
        Config config = new Config(Config.JSON);

        assertNull(config.loadFromStream(failingInputStream()));
        assertFalse(config.isCorrect());
    }

    private static InputStream failingInputStream() {
        return new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Test read failure");
            }
        };
    }

    @Test
    void detectsJsonWhenCreatingAConfigWithDefaults() throws IOException {
        Path file = tempDir.resolve("settings.json");
        ConfigSection defaults = new ConfigSection();
        defaults.set("mode", "survival");

        assertTrue(new Config().load(file.toString(), Config.DETECT, defaults));

        assertTrue(Files.readString(file).contains("\"mode\""));
        assertEquals("survival", new Config(file.toFile()).getString("mode"));
    }

    @Test
    void rejectsUnsupportedExtensionsBeforeCreatingAFile() {
        Path file = tempDir.resolve("settings.unsupported");
        Config config = new Config();

        assertFalse(config.load(file.toString()));
        assertFalse(Files.exists(file));
    }

    @Test
    void rejectsMalformedJsonWithoutOverwritingIt() throws IOException {
        Path file = tempDir.resolve("settings.json");
        String malformed = "{\"mode\":";
        Files.writeString(file, malformed);
        ConfigSection defaults = new ConfigSection();
        defaults.set("mode", "survival");
        Config config = new Config();

        assertFalse(config.load(file.toString(), Config.JSON, defaults));
        assertFalse(config.isCorrect());
        assertEquals(malformed, Files.readString(file));
    }

    @Test
    void rejectsMalformedJsonFromAStream() {
        Config config = new Config(Config.JSON);
        ByteArrayInputStream input = new ByteArrayInputStream("{\"mode\":".getBytes(StandardCharsets.UTF_8));

        assertFalse(config.load(input));
        assertFalse(config.isCorrect());
    }

    @Test
    void rejectsMalformedYamlWithoutOverwritingIt() throws IOException {
        Path file = tempDir.resolve("settings.yml");
        String malformed = "mode: [survival";
        Files.writeString(file, malformed);
        ConfigSection defaults = new ConfigSection();
        defaults.set("mode", "survival");
        Config config = new Config();

        assertFalse(config.load(file.toString(), Config.YAML, defaults));
        assertFalse(config.isCorrect());
        assertEquals(malformed, Files.readString(file));
    }

    @Test
    void rejectsYamlWithASequenceAsTheRoot() {
        Config config = new Config(Config.YAML);
        ByteArrayInputStream input = new ByteArrayInputStream("- survival".getBytes(StandardCharsets.UTF_8));

        assertFalse(config.load(input));
        assertFalse(config.isCorrect());
    }

    @Test
    void removesNestedKeysWithoutRemovingTheirSiblings() {
        Config config = new Config();
        config.set("settings.display.title", "Old title");
        config.set("settings.display.language", "en");

        config.remove("settings.display.title");
        config.remove("settings.display.missing");

        assertNull(config.get("settings.display.title"));
        assertEquals("en", config.getString("settings.display.language"));
    }

    @Test
    void removesLiteralDottedKeysBeforeLookingForNestedKeys() {
        Config config = new Config();
        config.set("settings.mode", "nested");
        config.getRootSection().put("settings.mode", "literal");

        assertEquals("literal", config.getString("settings.mode"));
        config.remove("settings.mode");

        assertEquals("nested", config.getString("settings.mode"));
    }

    @Test
    void loadsJsonObjectsAsConfigSections() throws IOException {
        Path file = tempDir.resolve("groups.json");
        Files.write(file, "{\"groups\":{\"admin\":{\"prefix\":\"[Admin]\"},\"members\":[{\"name\":\"Alex\"}]}}"
                .getBytes(StandardCharsets.UTF_8));

        Config config = new Config(file.toString(), Config.JSON);
        ConfigSection groups = config.getSection("groups");
        ConfigSection admin = groups.getSection("admin");

        assertInstanceOf(ConfigSection.class, config.get("groups"));
        assertInstanceOf(ConfigSection.class, groups.get("admin"));
        assertInstanceOf(ConfigSection.class, groups.getList("members").get(0));
        assertEquals("[Admin]", admin.getString("prefix"));
    }
}
