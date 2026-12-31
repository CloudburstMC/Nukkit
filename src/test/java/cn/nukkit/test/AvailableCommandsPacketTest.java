package cn.nukkit.test;

import cn.nukkit.command.data.CommandData;
import cn.nukkit.command.data.CommandDataVersions;
import cn.nukkit.command.data.CommandEnum;
import cn.nukkit.command.data.CommandOverload;
import cn.nukkit.command.data.CommandParameter;
import cn.nukkit.network.protocol.AvailableCommandsPacket;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AvailableCommandsPacketTest {
    @Test
    void preservesEnumValueOrderAndReusesIndexesAcrossEnums() {
        CommandEnum options = new CommandEnum("Options", "shared", "option", "shared");
        CommandOverload overload = new CommandOverload();
        overload.input.parameters = new CommandParameter[]{
                CommandParameter.newEnum("option", options),
                CommandParameter.newEnum("other", options)
        };
        CommandData command = new CommandData();
        command.aliases = new CommandEnum("Aliases", "alias", "shared");
        command.overloads.put("default", overload);
        CommandDataVersions versions = new CommandDataVersions();
        versions.versions.add(command);
        AvailableCommandsPacket packet = new AvailableCommandsPacket();
        packet.commands = Map.of("example", versions);
        packet.encode();
        packet.setOffset(0);

        assertEquals(AvailableCommandsPacket.NETWORK_ID & 0xff, packet.getUnsignedVarInt());
        assertEquals(3, packet.getUnsignedVarInt());
        assertEquals("alias", packet.getString());
        assertEquals("shared", packet.getString());
        assertEquals("option", packet.getString());
        assertEquals(0, packet.getUnsignedVarInt()); // Subcommand values
        assertEquals(0, packet.getUnsignedVarInt()); // Postfixes
        assertEquals(2, packet.getUnsignedVarInt());
        assertEquals("Aliases", packet.getString());
        assertEquals(2, packet.getUnsignedVarInt());
        assertEquals(0, packet.getLInt());
        assertEquals(1, packet.getLInt());
        assertEquals("Options", packet.getString());
        assertEquals(3, packet.getUnsignedVarInt());
        assertEquals(1, packet.getLInt());
        assertEquals(2, packet.getLInt());
        assertEquals(1, packet.getLInt());
    }
}
