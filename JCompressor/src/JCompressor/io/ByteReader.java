package JCompressor.io;

import JCompressor.constants.ErrorMessage;
import JCompressor.exceptions.ByteException;
import JCompressor.utils.File;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;

public class ByteReader extends ByteClass{
    public ByteReader(File file) {
        super(file);
    }
    public byte[] readAllBytes() throws ByteException {
        try {
            return Files.readAllBytes(file.getAbsolutePath());
        } catch (java.io.IOException e) {
            throw new ByteException(ErrorMessage.BYTE_READER_EXCEPTION.format(e));
        }
    }
    public byte[] readBytes(int bufferSize){
        try {
            open();
            ByteBuffer byteBuffer = ByteBuffer.allocate(bufferSize);
            byte[] data = null;
            int position = 0;
            long remainingBytes = fileChannel.size() - fileChannel.position();
            int dataSize = (int) Math.min((long) bufferSize, remainingBytes);
            if(fileChannel.read(byteBuffer) != -1){
                data = new byte[dataSize];
                byteBuffer.flip();
                while(byteBuffer.hasRemaining()){
                    data[position++] = byteBuffer.get();
                }
                byteBuffer.clear();
            }
            return data;
        } catch (IOException e) {
            throw new ByteException(ErrorMessage.BYTE_READER_EXCEPTION.format(e));
        }
    }
    public byte[] readBytes(){
        return readBytes(bufferSize);
    }
    public void setPosition(long pos){
        try {
            open();
            fileChannel.position(pos);
        }catch (IOException e){
            throw new ByteException(ErrorMessage.BYTE_READER_EXCEPTION.format(e));
        }
    }

}
