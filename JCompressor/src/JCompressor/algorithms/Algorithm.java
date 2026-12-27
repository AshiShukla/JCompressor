package JCompressor.algorithms;

import JCompressor.Archive.CompressedData;
import JCompressor.io.ByteWriter;
import JCompressor.utils.File;

import java.util.List;

public interface Algorithm {
    public int getID();
    public boolean verify();
    public void prepare(File file);
    public byte[] getMetadata();
    public void setMetadata(byte[] metadata);
    public byte[] compress(byte[] data);
    public byte[] decompress(byte[] data, byte padding);
    public void init();
    public CompressedData flushWriter();
    public void flushReader();
}
