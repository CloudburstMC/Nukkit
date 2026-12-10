package cn.nukkit.level.format.generic.serializer;

import cn.nukkit.block.Block;
import cn.nukkit.level.GlobalBlockPalette;
import cn.nukkit.level.format.leveldb.structure.LevelDBChunk;
import cn.nukkit.level.format.leveldb.structure.LevelDBChunkSection;
import cn.nukkit.level.util.BitArrayVersion;
import cn.nukkit.level.util.PalettedBlockStorage;
import cn.nukkit.utils.BinaryStream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NetworkBiomeSectionTest {

    private static final int SECTIONS = 24;

    @BeforeAll
    static void initPalettes() {
        // chunk sections need the block palettes, init may only run once per JVM
        Block.init();
        if (GlobalBlockPalette.getCurrentBlockPalette().getLegacyToRuntimeIdMap().isEmpty()) {
            GlobalBlockPalette.init();
        }
    }

    @Test
    void biomePalettesAreSentFromTheLowestSection() {
        LevelDBChunk chunk = new LevelDBChunk(null, new LevelDBChunkSection[0]) {
            @Override
            public int getSectionOffset() {
                return 4;
            }
        };
        // single-biome palettes, plains (1) everywhere except desert (2) in the lowest section
        PalettedBlockStorage[] palettes = new PalettedBlockStorage[SECTIONS];
        for (int i = 0; i < SECTIONS; i++) {
            palettes[i] = PalettedBlockStorage.createWithDefaultState(BitArrayVersion.V0, i == 0 ? 2 : 1);
        }
        chunk.setBiomes3d(palettes);

        BinaryStream stream = new BinaryStream(NetworkChunkSerializer.serialize3DBiomes(chunk, SECTIONS));
        for (int i = 0; i < SECTIONS; i++) {
            assertEquals(1, stream.getByte(), "header of section " + i); // single value, runtime palette
            assertEquals(i == 0 ? 2 : 1, stream.getVarInt(), "biome of section " + i);
        }
        assertEquals(true, stream.feof());
    }
}
