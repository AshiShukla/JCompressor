package JCompressor.Archive;

import JCompressor.algorithms.Algorithm;
import JCompressor.algorithms.huffman.Huffman;
import JCompressor.io.ByteReader;
import JCompressor.ui.Progress;
import JCompressor.utils.File;
import JCompressor.utils.FileManager;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public abstract class Archive{
    protected final ArchiveConfig config;
    protected List<File> files;
    protected List<Long> entries;
    protected ArchiveHeader archiveHeader;
    protected ArchiveFooter archiveFooter;
    protected ArchiveOffsetTable archiveOffsetTable;
    protected final List<String> algorithmIds;
    protected Algorithm algorithm;
    protected int checksum;//CRC32
    protected long archiveSize;
    protected File archiveFile;
    protected ByteReader byteReader;
    protected Progress progress;
    protected final long compressedFileSizeOffset;
    protected final long entryChecksumOffset;
    protected final long entryMetadataOffset;
    protected Archive(ArchiveConfig config){
        algorithmIds = List.of("huffman");
        entries = new ArrayList<>();
        archiveOffsetTable = new ArchiveOffsetTable();
        this.config = config;
        compressedFileSizeOffset = 20;//header metadata size
        entryMetadataOffset = 36; // entry metadata size
        entryChecksumOffset = 32; // CRC32 checksum offset
    }
    protected void setAlgorithm(String algorithm){
        this.algorithm  = switch(algorithm){
            case "huffman" -> new Huffman();
            default -> null;
        };
    }
    protected Object buildHeader(){
        if(config.compress) {
            long originalFileSize = FileManager.getPathSize(config.source);
            progress = new Progress(originalFileSize);
            if(files == null) buildFiles();
            archiveHeader =  new ArchiveHeader((byte) files.size(),
                    (byte) algorithmIds.indexOf(config.algorithm),
                    0L, originalFileSize);
            return ByteBuffer.allocate(archiveHeader.getHEADER_SIZE())
                    .put(archiveHeader.getMAGIC_NUMBER().getBytes(StandardCharsets.US_ASCII))
                    .put(archiveHeader.getVersion())
                    .put(archiveHeader.getVersion())
                    .put(archiveHeader.getAlgorithmId())
                    .putShort(archiveHeader.getNumberOfFiles())
                    .putLong(archiveHeader.getArchiveCreationTime())
                    .putLong(archiveHeader.getOriginalFileSize())
                    .putLong(archiveHeader.getOffsetTableOffset())
                    .array();
        }
        else{
            archiveHeader = new ArchiveHeader();
            byte[] header = byteReader.readBytes(archiveHeader.getHEADER_SIZE());
            ByteBuffer byteBuffer = ByteBuffer.wrap(header);
            byteBuffer.position(5);
            archiveHeader
            .setFlags(byteBuffer.get())
            .setAlgorithmId(byteBuffer.get())
            .setNumberOfFiles(byteBuffer.getShort())
            .setArchiveCreationTime(byteBuffer.getLong())
            .setOriginalFileSize(byteBuffer.getLong())
            .setOffsetTableOffset(byteBuffer.getLong());
            progress = new Progress(archiveHeader.getOriginalFileSize());
            return archiveHeader;
        }
    }
    protected Object buildFooter(){
        if(config.compress) {
            archiveFooter = new ArchiveFooter(checksum, archiveSize);
            return ByteBuffer.allocate(ArchiveFooter.getFOOTER_SIZE())
                    .putInt(archiveFooter.getChecksum())
                    .putLong(archiveFooter.getArchiveSize())
                    .array();
        }
        else{
            archiveFooter = new ArchiveFooter();
            File file = FileManager.getFile(config.source);
            byteReader.setPosition(file.getSize() - ArchiveFooter.getFOOTER_SIZE());
            byte[] footer = byteReader.readBytes(ArchiveFooter.getFOOTER_SIZE());
            ByteBuffer byteBuffer = ByteBuffer.wrap(footer);
            return archiveFooter
                    .setChecksum(byteBuffer.getInt())
                    .setArchiveSize(byteBuffer.getLong());
        }
    }
    protected Object buildOffsetTable(){
        if(config.compress){
            List<Long> entries = archiveOffsetTable.getOffsetTable();
            ByteBuffer offsetTable = ByteBuffer.allocate( Long.BYTES * entries.size());
            for(Long entry: entries) offsetTable.putLong(entry); // entry offset
            return offsetTable.array();
        }
        else{
            archiveOffsetTable = new ArchiveOffsetTable();
            byteReader.setPosition(archiveHeader.getOffsetTableOffset());
            File file = FileManager.getFile(config.source);
            int offsetSize = (int) (file.getSize() - archiveHeader.getOffsetTableOffset() - ArchiveFooter.getFOOTER_SIZE());
            byte[] offsetTable = byteReader.readBytes(offsetSize);
            ByteBuffer byteBuffer = ByteBuffer.wrap(offsetTable);
            while(byteBuffer.hasRemaining()){
                archiveOffsetTable.addOffset(byteBuffer.getLong());
            }
            return archiveOffsetTable;
        }
    }
    protected void buildFiles(){
        files = FileManager.getAllFiles(config.source);
    }
    public void compress(){}
    public void decompress(){}

    public long getArchiveSize() {
        return archiveFile.getSize();
    }

    public void setArchiveSize(long archiveSize) {
        this.archiveSize = archiveSize;
    }
    private long calculateChecksum(File file, long size){
        CRC crc = new CRC();
        ByteReader reader = new ByteReader(file);
        int bufferSize = reader.getBufferSize();
        while(size > 0){
            byte[] data = reader.readBytes(size > bufferSize ? bufferSize : (int) size);
            crc.addBytes(data);
            size -= data.length;
        }
        return crc.getChecksum();
    }
    public void calculateChecksum(){
        long fileSize = archiveFile.getSize();
        if(!config.compress) fileSize -= 12;
        checksum = (int) calculateChecksum(archiveFile, fileSize);
    }
    public long getChecksum(){
        return Integer.toUnsignedLong(checksum);
    }
}
