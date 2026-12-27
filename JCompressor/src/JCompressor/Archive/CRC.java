package JCompressor.Archive;

import java.util.zip.CRC32;

public class CRC {
    private CRC32 crc;
    public CRC(){
        crc = new CRC32();
    }
    public void addByte(byte data){
        crc.update(data);
    }
    public void addBytes(byte[] data){
        crc.update(data);
    }
    public long getChecksum(){
        return crc.getValue();
    }
    public void reset(){
        crc.reset();
    }
}
