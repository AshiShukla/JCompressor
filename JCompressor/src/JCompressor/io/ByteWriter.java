package JCompressor.io;

import JCompressor.constants.ErrorMessage;
import JCompressor.exceptions.ByteException;
import JCompressor.utils.File;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;

public class ByteWriter extends ByteClass{
    public ByteWriter(File file) {
        super(file);
    }
    public int append(byte[] data) throws ByteException {
        try {
            open();
            return write(data, fileChannel.size());
        } catch (IOException e) {
            throw new ByteException(ErrorMessage.BYTE_READER_EXCEPTION.format(e));
        }
    }
    public int write(byte[] data, long pos) throws ByteException{
        try{
            open();
            fileChannel.position(pos);
            ByteBuffer buffer = ByteBuffer.wrap(data);
            return fileChannel.write(buffer);
        }
        catch (IOException e) {
            throw new ByteException(ErrorMessage.BYTE_READER_EXCEPTION.format(e));
        }
    }
}
