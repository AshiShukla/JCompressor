package JCompressor.algorithms.huffman;

public class HuffmanCode {
    protected byte[] code;
    protected byte length;

    public HuffmanCode(byte[] code, byte length) {
        this.code = code.clone();
        this.length = length;
    }
}
