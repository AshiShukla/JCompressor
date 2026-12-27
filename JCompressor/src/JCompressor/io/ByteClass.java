package JCompressor.io;

import JCompressor.constants.ErrorMessage;
import JCompressor.exceptions.ByteException;
import JCompressor.utils.File;

import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;

public class ByteClass {
    protected File file;
    protected FileChannel fileChannel;
    //Buffer size = 8 Kb
    protected int bufferSize = 8192;
//    protected int bufferSize = 104857600;
    protected final int minBufferSize = 8192;
    public ByteClass(File file){
        this.file = file;
    }
    protected void open(){
        if(fileChannel == null || !fileChannel.isOpen()){
            try {
                fileChannel = FileChannel.open(file.getAbsolutePath(),
                        StandardOpenOption.READ,
                        StandardOpenOption.WRITE);
            } catch (java.io.IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
    protected void close() throws ByteException {
        if(fileChannel.isOpen()) {
            try {
                fileChannel.close();
            } catch (java.io.IOException e) {
                throw new ByteException(ErrorMessage.ERROR_OPENING_FILE.format(e));
            }
        }
    }
    protected void setBufferSize(int size) throws ByteException {
        if(size < minBufferSize)
            throw  new ByteException(ErrorMessage.INVALID_BUFFER_SIZE.format("Minimum Buffer size: 8192 Bytes"));
        bufferSize = size;
    }
    public int getBufferSize(){
        return bufferSize;
    }
}
