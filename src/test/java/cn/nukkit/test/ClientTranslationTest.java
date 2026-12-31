package cn.nukkit.test;

import cn.nukkit.lang.BaseLang;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientTranslationTest {
    private final BaseLang language = new BaseLang("eng");

    @Test
    void mapsAllowlistResultsToBedrockKeys() {
        for (String action : new String[]{"list", "enabled", "disabled", "reloaded", "add.success", "remove.success"}) {
            assertEquals("commands.allowlist." + action,
                    language.translateClientMessage("commands.whitelist." + action, new String[0]));
        }
    }

    @Test
    void mapsNegativeExperienceWithoutChangingServerTranslations() {
        String key = "commands.xp.success.levels.minus";
        String[] parameters = {"5", "Alex"};

        assertEquals("commands.xp.success.negative.levels", language.translateClientMessage(key, parameters));
        assertEquals("5", parameters[0]);
        assertEquals("Alex", parameters[1]);
        assertEquals("Turned on the whitelist", language.translateString("commands.whitelist.enabled"));
    }

    @Test
    void keepsClientKeysAndStillTranslatesNukkitKeys() {
        assertEquals("commands.gamemode.success.self",
                language.translateClientMessage("commands.gamemode.success.self", new String[]{"Survival"}));
        assertEquals(language.get("nukkit.command.whitelist.description"),
                language.translateClientMessage("nukkit.command.whitelist.description", new String[0]));
    }
}
