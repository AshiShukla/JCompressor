package JCompressor.Archive;

import JCompressor.utils.File;
import JCompressor.utils.FileManager;

import java.nio.file.Path;
import java.util.List;

public class ArchiveHeader {
    private final String MAGIC_NUMBER;
    private final byte version;
    private byte flags;
    private byte algorithmId;
    private short numberOfFiles;
    private long archiveCreationTime;
    private long offsetTableOffset;
    private long originalFileSize;
    private final int HEADER_SIZE;
    private final long offsetTableOffsetOffset;
    public ArchiveHeader() {
        MAGIC_NUMBER = "JCMP";
        version = (byte) 1;
        flags = (byte) 0;
        HEADER_SIZE = 33;
        offsetTableOffsetOffset = 25L;
    }
    public ArchiveHeader(byte numberOfFiles, byte algorithmId, long offsetTableOffset, long originalFileSize){
        this();
        this.numberOfFiles = numberOfFiles;
        this.algorithmId = algorithmId;
        this.offsetTableOffset = offsetTableOffset;
        this.archiveCreationTime = System.currentTimeMillis();
        this.originalFileSize = originalFileSize;
    }

    public String getMAGIC_NUMBER() {
        return MAGIC_NUMBER;
    }

    public byte getVersion() {
        return version;
    }

    public byte getFlags() {
        return flags;
    }

    public ArchiveHeader setFlags(byte flags) {
        this.flags = flags;
        return this;
    }

    public byte getAlgorithmId() {
        return algorithmId;
    }

    public ArchiveHeader setAlgorithmId(byte algorithmId) {
        this.algorithmId = algorithmId;
        return this;
    }

    public short getNumberOfFiles() {
        return numberOfFiles;
    }

    public ArchiveHeader setNumberOfFiles(short numberOfFiles) {
        this.numberOfFiles = numberOfFiles;
        return this;
    }

    public long getArchiveCreationTime() {
        return archiveCreationTime;
    }

    public ArchiveHeader setArchiveCreationTime(long archiveCreationTime) {
        this.archiveCreationTime = archiveCreationTime;
        return this;
    }

    public long getOffsetTableOffset() {
        return offsetTableOffset;
    }

    public ArchiveHeader setOffsetTableOffset(long offsetTableOffset) {
        this.offsetTableOffset = offsetTableOffset;
        return this;
    }

    public long getOriginalFileSize() {
        return originalFileSize;
    }

    public ArchiveHeader setOriginalFileSize(long originalFileSize) {
        this.originalFileSize = originalFileSize;
        return this;
    }

    public int getHEADER_SIZE() {
        return HEADER_SIZE;
    }

    public long getOffsetTableOffsetOffset() {
        return offsetTableOffsetOffset;
    }
}
