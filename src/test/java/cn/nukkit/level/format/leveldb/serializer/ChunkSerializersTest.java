package cn.nukkit.level.format.leveldb.serializer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChunkSerializersTest {

    @Test
    void readsChunkVersionsUpTo41() {
        assertSame(ChunkSerializerV3.INSTANCE, ChunkSerializers.getChunkSerializer(3));
        assertSame(ChunkSerializerV3.INSTANCE, ChunkSerializers.getChunkSerializer(40));
        assertSame(ChunkSerializerV3.INSTANCE, ChunkSerializers.getChunkSerializer(41));
    }

    @Test
    void rejectsUnknownChunkVersions() {
        assertThrows(IllegalArgumentException.class, () -> ChunkSerializers.getChunkSerializer(2));
        assertThrows(IllegalArgumentException.class, () -> ChunkSerializers.getChunkSerializer(42));
    }
}
