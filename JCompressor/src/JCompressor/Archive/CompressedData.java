package JCompressor.Archive;

import java.util.List;

public class CompressedData {
    protected byte data;
    protected byte length;

    public CompressedData(byte data, byte length) {
        this.length = length;
        this.data = data;
    }
}
