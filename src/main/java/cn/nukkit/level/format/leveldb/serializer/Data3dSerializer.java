package cn.nukkit.level.format.leveldb.serializer;

import cn.nukkit.level.DimensionData;
import cn.nukkit.level.format.leveldb.LevelDBKey;
import cn.nukkit.level.format.leveldb.structure.ChunkBuilder;
import cn.nukkit.level.format.leveldb.structure.LevelDBChunk;
import cn.nukkit.level.util.BitArrayVersion;
import cn.nukkit.level.util.PalettedBlockStorage;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import org.iq80.leveldb.DB;
import org.iq80.leveldb.WriteBatch;

public class Data3dSerializer {

    public static void serialize(WriteBatch db, LevelDBChunk chunk) {
        DimensionData dimensionData = chunk.getProvider().getLevel().getDimensionData();

        ByteBuf buffer  = ByteBufAllocator.DEFAULT.ioBuffer();
        try {
            byte[] heightMap = chunk.getHeightMapArray();
            for (int height : heightMap) {
                buffer.writeShortLE(height);
            }

            writeBiomePalettes(buffer, chunk, dimensionData.getHeight() >> 4);

            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            db.put(LevelDBKey.DATA_3D.getKey(chunk.getX(), chunk.getZ(), chunk.getProvider().getLevel().getDimension()), data);
        } finally {
            buffer.release();
        }
    }

    public static void deserialize(DB db, ChunkBuilder builder) {
        DimensionData dimensionData = builder.getProvider().getLevel().getDimensionData();

        byte[] data3d = db.get(LevelDBKey.DATA_3D.getKey(builder.getX(), builder.getZ(), dimensionData.getDimensionId()));
        if (data3d == null || data3d.length < 1) {
            return;
        }

        int[] heightMap = new int[256];
        PalettedBlockStorage[] biomes;

        ByteBuf buffer = ByteBufAllocator.DEFAULT.ioBuffer(data3d.length);
        try {
            buffer.writeBytes(data3d);
            for (int i = 0; i < 256; i++) {
                heightMap[i] = buffer.readUnsignedShortLE();
            }

            biomes = readBiomePalettes(buffer, dimensionData.getHeight() >> 4);
        } finally {
            buffer.release();
        }

        builder.heightMap(heightMap);
        builder.biomes3d(biomes);
    }

    /**
     * Writes the biome palettes from the lowest section up, the order {@link #readBiomePalettes} restores them in.
     */
    public static void writeBiomePalettes(ByteBuf buffer, LevelDBChunk chunk, int sectionCount) {
        // getBiomeStorage takes the section Y, not the index of the palette
        int sectionOffset = chunk.getSectionOffset();
        for (int i = 0; i < sectionCount; i++) {
            chunk.getBiomeStorage(i - sectionOffset).writeToStorage(buffer);
        }
    }

    /**
     * @return the biome palettes indexed from the lowest section up
     */
    public static PalettedBlockStorage[] readBiomePalettes(ByteBuf buffer, int sectionCount) {
        PalettedBlockStorage[] biomes = new PalettedBlockStorage[sectionCount];
        for (int i = 0; i < biomes.length; i++) {
            PalettedBlockStorage storage = readPalettedBiomes(buffer);
            if (storage == null && i == 0) {
                throw new IllegalStateException("First biome palette can not point to previous!");
            }

            if (storage == null) {
                storage = biomes[i - 1].copy();
            }
            biomes[i] = storage;
        }
        return biomes;
    }

    public static PalettedBlockStorage readPalettedBiomes(ByteBuf buffer) {
        int index = buffer.readerIndex();
        int size = buffer.readUnsignedByte() >> 1;
        if (size == 127) {
            // This means this paletted storage had the flag pointing to the previous one
            return null;
        }

        buffer.readerIndex(index);
        PalettedBlockStorage storage = PalettedBlockStorage.createWithDefaultState(BitArrayVersion.V0, 0);
        storage.readFromStorage(buffer);
        return storage;
    }
}
