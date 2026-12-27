package JCompressor.Archive;

import JCompressor.exceptions.ByteException;
import JCompressor.io.ByteReader;
import JCompressor.io.ByteWriter;
import JCompressor.utils.File;
import JCompressor.utils.FileManager;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class Compressor extends Archive{
    public Compressor(ArchiveConfig config){
        super(config);
        setAlgorithm(config.algorithm);
    }
    private void compressFile(File file){
        ByteWriter writer = new ByteWriter(archiveFile);
        long entryOffset = archiveFile.getSize();
        archiveOffsetTable.addOffset(entryOffset);
        if(file.isFile()) algorithm.prepare(file);
        String entryMarker = "<ENTRY>";
        char type = file.isFile() ? 'F' : 'D';
        short fileNameLength = (short) file.getName().length();
        short fileRelativePathLength = (short) file.getRelativePath().toString().length();
        long originalFileSize = file.getSize();
        long compressedFileSize = 0;
        byte[] algorithmMetadata = file.isFile() ? algorithm.getMetadata() : new byte[0];
        int algorithmMetadataSize = algorithmMetadata.length;
        int crc32 = 0;
        String fileName = file.getName();
        String relativePath = file.getRelativePath().toString();
        String endMarker = "<END!>";
        byte[] fileEntry = ByteBuffer.allocate((int) entryMetadataOffset + fileNameLength + fileRelativePathLength + algorithmMetadataSize)
                .put(entryMarker.getBytes(StandardCharsets.US_ASCII))
                .put((byte)type)
                .putShort(fileNameLength)
                .putShort(fileRelativePathLength)
                .putLong(originalFileSize)
                .putLong(compressedFileSize)
                .putInt(algorithmMetadataSize)
                .putInt(crc32)
                .put(fileName.getBytes(StandardCharsets.US_ASCII))
                .put(relativePath.getBytes(StandardCharsets.US_ASCII))
                .put(algorithmMetadata)
                .array();
        writer.append(fileEntry);
        //compression logic
        long checksum = 0L;
        if(file.isFile()) {
            CRC crc = new CRC();
            ByteReader byteReader = new ByteReader(file);
            byte[] data;
            while ((data = byteReader.readBytes()) != null) {
                byte[] compress = algorithm.compress(data);
                writer.append(compress);
                compressedFileSize += compress.length;
                progress.complete(data.length);
                crc.addBytes(data);
            }
            CompressedData compressedData = algorithm.flushWriter();
            if (compressedData.length != 0) {
                writer.append(new byte[]{compressedData.data});
                compressedFileSize++;
                writer.append(new byte[]{(byte)( 8 - Byte.toUnsignedInt(compressedData.length))});
            }
            else{
                writer.append(new byte[]{(byte)0});
            }
            checksum = crc.getChecksum();
        }
        writer.write(ByteBuffer.allocate(Integer.BYTES).putInt((int) checksum).array(),entryOffset + entryChecksumOffset);
        writer.write(ByteBuffer.allocate(Long.BYTES).putLong(compressedFileSize).array(),entryOffset + compressedFileSizeOffset);
        writer.append(endMarker.getBytes(StandardCharsets.US_ASCII));
    }
    @Override
    public void compress() throws ByteException {
        buildFiles();
        File root = files.getFirst();
        String archiveFileName = (root.isFile() ?
                root.getName().substring(0, root.getName().lastIndexOf('.')) :
                root.getName()) + config.EXTENSION;
        Path archivePath = Path.of(config.destination + "\\" + archiveFileName);
        archiveFile = FileManager.createFile(archivePath);
        byte[] archiveHeader = (byte[]) buildHeader();
        ByteWriter writer = new ByteWriter(archiveFile);
        archiveOffsetTable.addOffset(0L);
        writer.write(archiveHeader, 0);
        for(File file: files){
            compressFile(file);
        }
        long offsetTablePosition = getArchiveSize();
        writer.append((byte[]) buildOffsetTable());
        writer.append(ByteBuffer.allocate(Long.BYTES).putLong(getArchiveSize() + Long.BYTES).array());
        writer.write(ByteBuffer.allocate(Long.BYTES).putLong(offsetTablePosition).array(), this.archiveHeader.getOffsetTableOffsetOffset());
        setArchiveSize(getArchiveSize() + Long.BYTES + Integer.BYTES);
        calculateChecksum();
        writer.append((byte[]) buildFooter());
    }

}
