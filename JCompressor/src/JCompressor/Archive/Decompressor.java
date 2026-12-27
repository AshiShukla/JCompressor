package JCompressor.Archive;

import JCompressor.constants.ErrorMessage;
import JCompressor.exceptions.AlgorithmException;
import JCompressor.io.ByteReader;
import JCompressor.io.ByteWriter;
import JCompressor.utils.File;
import JCompressor.utils.FileManager;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

public class Decompressor extends Archive{
    public Decompressor(ArchiveConfig config){
        super(config);
        File file = FileManager.getFile(config.source);
        byteReader = new ByteReader(file);
        archiveFile = FileManager.getFile(config.source);
        buildHeader();
        buildFooter();
        buildOffsetTable();
        setAlgorithm(algorithmIds.get(archiveHeader.getAlgorithmId()));
        calculateChecksum();
        if(Integer.toUnsignedLong(checksum) != Integer.toUnsignedLong(archiveFooter.getChecksum())){
            throw new AlgorithmException(ErrorMessage.CORRUPTED_FILE.getMessage());
        }
    }
    public void decompressFile(File file, long pos, long size, byte padding, long checksum){
        ByteWriter byteWriter = new ByteWriter(file);
        CRC crc = new CRC();
        byteReader.setPosition(pos);
        int bufferSize = byteReader.getBufferSize();
        while(size > 0) {
            int buffer = size < bufferSize ? (int) size : bufferSize;
            byte[] compressedData = byteReader.readBytes(buffer);
            byte[] decompressedData = algorithm.decompress(compressedData, size - buffer > 0 ? 0 : padding);
            crc.addBytes(decompressedData);
            progress.complete(decompressedData.length);
            byteWriter.append(decompressedData);
            size -= buffer;
        }
        if(checksum != crc.getChecksum()){
            throw new AlgorithmException(ErrorMessage.CORRUPTED_FILE.getMessage());
        }
        algorithm.flushReader();
    }
    public void decompress(){
        List<Long> entries = archiveOffsetTable.getOffsetTable();
        int n = entries.size();
        for(int i = 1; i < n - 1; i++){
            long entryOffset = entries.get(i);
            byteReader.setPosition(entryOffset);
            byte[] data = byteReader.readBytes((int) entryMetadataOffset);
            ByteBuffer byteBuffer = ByteBuffer.wrap(data);
            byteBuffer.position(7);
            char type = (char) byteBuffer.get();
            short fileNameLength = byteBuffer.getShort();
            short fileRelativePathLength = byteBuffer.getShort();
            long originalFileSize = byteBuffer.getLong();
            long compressedFileSize = byteBuffer.getLong();
            int metadataSize = byteBuffer.getInt();
            long checksum = Integer.toUnsignedLong(byteBuffer.getInt());
            data = byteReader.readBytes(fileNameLength + fileRelativePathLength + metadataSize);
            byteBuffer = ByteBuffer.wrap(data);
            data = new byte[fileNameLength];
            byteBuffer.get(data);
            String fileName = new String(data, StandardCharsets.US_ASCII);
            data = new byte[fileRelativePathLength];
            byteBuffer.get(data);
            String relativePath = new String(data, StandardCharsets.US_ASCII);
            byte[] metadata = new byte[metadataSize];
            byteBuffer.get(metadata);
            byteReader.setPosition(entryOffset + (int) entryMetadataOffset + fileNameLength + fileRelativePathLength + metadataSize + compressedFileSize);
            data = byteReader.readBytes(1);
            byte bytePadding = data[0];
            Path filePath = FileManager.resolvePath(config.destination, relativePath);
            if(type == 'F'){
                algorithm.setMetadata(metadata);
                File file = FileManager.createFile(filePath);
                long pos = entryOffset + (int) entryMetadataOffset + fileNameLength + fileRelativePathLength + metadataSize;
                decompressFile(file, pos, compressedFileSize, bytePadding, checksum);
            }
            else{
                File file = FileManager.createDir(filePath);
            }
        }
    }
}
