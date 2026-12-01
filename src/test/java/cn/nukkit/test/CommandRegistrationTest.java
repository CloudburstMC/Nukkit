package cn.nukkit.test;

import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.command.SimpleCommandMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandRegistrationTest {
    @Test
    void unregisterRemovesAllNamesAndAllowsRegistrationAgain() {
        SimpleCommandMap map = new SimpleCommandMap(null);
        Command command = command("example", "examplealias");

        assertTrue(map.register("plugin", command));
        assertSame(command, map.getCommand("example"));
        assertSame(command, map.getCommand("examplealias"));
        assertSame(command, map.getCommand("plugin:example"));
        assertSame(command, map.getCommand("plugin:examplealias"));

        assertTrue(command.unregister(map));
        assertFalse(command.isRegistered());
        assertNull(map.getCommand("example"));
        assertNull(map.getCommand("examplealias"));
        assertNull(map.getCommand("plugin:example"));
        assertNull(map.getCommand("plugin:examplealias"));
        assertTrue(map.register("plugin", command));
        assertSame(command, map.getCommand("examplealias"));
    }

    @Test
    void onlyTheOwningMapCanUnregisterOrReuseARegisteredCommand() {
        SimpleCommandMap owner = new SimpleCommandMap(null);
        SimpleCommandMap other = new SimpleCommandMap(null);
        Command command = command("example");

        assertTrue(owner.register("plugin", command));
        assertFalse(command.unregister(other));
        assertFalse(other.register("other", command));
        assertNull(other.getCommand("example"));
        assertNull(other.getCommand("other:example"));
        assertSame(command, owner.getCommand("example"));
        assertTrue(command.isRegistered());
    }

    @Test
    void unregisteringFallbackPreservesTheExistingCommand() {
        SimpleCommandMap map = new SimpleCommandMap(null);
        Command original = command("example");
        Command fallback = command("example");

        assertTrue(map.register("original", original));
        assertFalse(map.register("fallback", fallback));
        assertSame(fallback, map.getCommand("fallback:example"));
        assertTrue(fallback.unregister(map));
        assertNull(map.getCommand("fallback:example"));
        assertSame(original, map.getCommand("example"));
    }

    @Test
    void clearCommandsUnregistersPluginCommandsAndRestoresDefaults() {
        SimpleCommandMap map = new SimpleCommandMap(null);
        Command command = command("example", "examplealias");
        assertTrue(map.register("plugin", command));

        map.clearCommands();

        assertFalse(command.isRegistered());
        assertNull(map.getCommand("plugin:examplealias"));
        assertNotNull(map.getCommand("version"));
    }

    private Command command(String name, String... aliases) {
        return new Command(name, "", null, aliases) {
            @Override
            public boolean execute(CommandSender sender, String commandLabel, String[] args) {
                return true;
            }
        };
    }
}
