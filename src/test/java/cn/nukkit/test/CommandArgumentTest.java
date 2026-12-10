package cn.nukkit.test;

import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.command.SimpleCommandMap;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandArgumentTest {
    @Test
    void preservesAnEmptyQuotedArgumentBeforeAnotherArgument() {
        assertArrayEquals(new String[]{"", "next"}, dispatch("example \"\" next"));
    }

    @Test
    void preservesTrailingEmptyArgumentsWithoutAddingArgumentsForSpaces() {
        assertArrayEquals(new String[]{"two words", "", ""}, dispatch("example  \"two words\"  \"\" \"\"  "));
    }

    @Test
    void stillTreatsEscapedQuotesAsLiteralCharacters() {
        assertArrayEquals(new String[]{"\"\""}, dispatch("example \\\"\\\""));
    }

    private static String[] dispatch(String commandLine) {
        AtomicReference<String[]> received = new AtomicReference<>();
        SimpleCommandMap map = new SimpleCommandMap(null);
        map.register("test", new Command("example") {
            @Override
            public boolean execute(CommandSender sender, String commandLabel, String[] args) {
                received.set(args);
                return true;
            }
        });
        assertTrue(map.dispatch(null, commandLine));
        return received.get();
    }
}
