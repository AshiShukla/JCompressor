package JCompressor.io;

import java.util.ArrayList;
import java.util.List;

public class BitReader {
    protected int position;
    private List<Boolean> data;
    private byte padding;
    public BitReader(){
        this.data = new ArrayList<>();
        position = 0;
    }
    public void setPosition(int position){
        this.position = position;
    }
    public void addByte(byte data){
        for(int i = 7; i >= 0; i--){
            this.data.add((data & (1 << i)) > 0 ? true : false);
        }
    }
    public void addBytes(byte[] data){
        for(byte d: data){
            addByte(d);
        }
    }
    public void setPadding(byte padding){
        this.padding = padding;
    }
    public void addBits(boolean[] bits){
        for(boolean bit: bits) data.add(bit);
    }
    public void clear(){
        position = 0;
        data.clear();
    }
    public Boolean getBit(){
        if(position > data.size() - padding) return null;
        return data.get(position++);
    }
    public boolean[] getBits(){
        int size = data.size() - padding - position, i = 0;
        boolean[] bits = new boolean[size];
        while (size-- > 0){
            bits[i++] = getBit();
        }
        return bits;
    }
}
