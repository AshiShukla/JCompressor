package JCompressor.io;

import java.util.ArrayList;
import java.util.List;

public class BitWriter {
    private List<Byte> bitBuffer;
    private byte length;
    public BitWriter(){
        bitBuffer = new ArrayList<>();
        length = 0;
    }
    public void addBits(byte bits, byte len){
        Byte data = 0;
        for(int l = 8; l > 8 - len; l--){
            if(length != 0) data = bitBuffer.removeLast();
            byte bit = (byte)(bits & (1 << (l - 1)));
            if(bit != 0){
                data = (byte)(data | (1 << (7 - length)));
            }
            length = (byte) ((length + 1) % 8);
            bitBuffer.add(data);
            data = 0;
        }
    }
    public void addBits(byte[] bits, int len){
        for(byte b: bits){
            addBits(b, (byte)(len >= 8 ? 8 : len));
            len -= 8;
        }
    }
    public List<Byte> getAllBytes(){
        List<Byte> data = new ArrayList<>(bitBuffer);
        bitBuffer.clear();
        return data;
    }
    public List<Byte> getBytes(){
        List<Byte> data = new ArrayList<>(bitBuffer);
        if(length != 0){
            byte bits = data.getLast();
            data.removeLast();
            bitBuffer.clear();
            bitBuffer.add(bits);
        }
        else{
            bitBuffer.clear();
        }
        return data;
    }
    public byte flush(){
        return !bitBuffer.isEmpty() ? bitBuffer.getLast() : 0;
    }
    public byte getPadding(){
        return length;
    }
}
