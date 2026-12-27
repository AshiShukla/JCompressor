package JCompressor.algorithms.huffman;

import JCompressor.Archive.CompressedData;
import JCompressor.algorithms.Algorithm;
import JCompressor.algorithms.Pair;
import JCompressor.constants.ErrorMessage;
import JCompressor.exceptions.AlgorithmException;
import JCompressor.io.BitReader;
import JCompressor.io.BitWriter;
import JCompressor.io.ByteReader;
import JCompressor.io.ByteWriter;
import JCompressor.utils.File;

import java.io.*;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

public class Huffman implements Algorithm {
    private static final int ID;
    private long[] frequency;
    private HuffmanCode[] codeTable;
    private final int range = 256;
    private final int offset = Math.abs(Byte.MIN_VALUE);
    private PriorityQueue<Node> pq;
    private Node root;
    private int nodeCount;
    private byte[] metadata;
    private BitWriter bitWriter;
    private BitReader bitReader;
    static{
        ID = 1;
    }
    public Huffman(){
        init();
    }
    @Override
    public int getID() {
        return ID;
    }

    @Override
    public boolean verify() {
        return false;
    }
    @Override
    public void init(){
        frequency = new long[range];
        codeTable = new HuffmanCode[range];
        pq = new PriorityQueue<>((a, b)->Long.compare(a.getFrequency(), b.getFrequency()));
        bitWriter = new BitWriter();
        bitReader = new BitReader();
    }
    @Override
    public void prepare(File file) {
        init();
        ByteReader byteReader = new ByteReader(file);
        byte[] data;
        while((data = byteReader.readBytes()) != null){
            appendBytes(data);
        }
        prepareQueue();
        processNodes();
        buildTable();
    }

    @Override
    public byte[] getMetadata() {
        if(root == null) throw new AlgorithmException(ErrorMessage.METADATA_EXCEPTION.getMessage());
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try(ObjectOutputStream oos = new ObjectOutputStream(bos)){
            oos.writeObject(root);
            metadata = bos.toByteArray();
        } catch (IOException e) {
            throw new AlgorithmException(ErrorMessage.METADATA_EXCEPTION.getMessage());
        }
        return metadata;
    }

    @Override
    public void setMetadata(byte[] metadata) {
        this.metadata = metadata;
        ByteArrayInputStream bis = new ByteArrayInputStream(metadata);
        try(ObjectInputStream ois = new ObjectInputStream(bis)){
            root = (Node) ois.readObject();
        } catch (Exception e) {
            throw new AlgorithmException(ErrorMessage.METADATA_EXCEPTION.getMessage());
        }
    }

    @Override
    public byte[] compress(byte[] data) {
        for(byte b: data){
            HuffmanCode huffmanCode = codeTable[Byte.toUnsignedInt(b)];
            bitWriter.addBits(huffmanCode.code, huffmanCode.length);
        }
        List<Byte> bytes = bitWriter.getBytes();
        byte[] compressed = new byte[bytes.size()];
        for(int i = 0; i < bytes.size(); i++){
            compressed[i] = bytes.get(i);
        }
        return compressed;
    }
    @Override
    public CompressedData flushWriter() {
        byte length = bitWriter.getPadding();
        byte lastByte = bitWriter.flush();
        return new CompressedData(lastByte, length);
    }
    public  Pair<byte[], Integer> decompressBits(boolean[] bits){
        if(root == null) throw new AlgorithmException(ErrorMessage.METADATA_EXCEPTION.getMessage());
        List<Byte> data = new ArrayList<>();
        int position = 0;
        Node pointer = root;
        for(int i = 0; i < bits.length; i++){
            if(pointer.left == null && pointer.right == null){
                data.add(pointer.getSymbol());
                pointer = root;
                position = i + 1;
            }
            else {
                if (!bits[i]) pointer = pointer.left;
                else pointer = pointer.right;
            }
        }
        int size = data.size();
        byte[] decompressedBytes = new byte[size];
        for(int i = 0; i < size; i++) decompressedBytes[i] = data.get(i);
        return new Pair<>(decompressedBytes, position);
    }
    @Override
    public void flushReader() {
        bitReader.clear();
    }
    @Override
    public byte[] decompress(byte[] data, byte padding) {
        bitReader.setPadding(padding);
        bitReader.addBytes(data);
        boolean[] bits = bitReader.getBits();
        Pair<byte[], Integer> decompressed = decompressBits(bits);
        bitReader.clear();
        bitReader.addBits(Arrays.copyOfRange(bits, decompressed.getValue(), bits.length));
        return decompressed.getKey();
    }
    private void appendBytes(byte[] data) {
        for (byte d : data) frequency[Byte.toUnsignedInt(d)]++;
    }
    private void prepareQueue(){
        for(int i = 0; i < range; i++){
            if(frequency[i] != 0) {
                Node node = new Node((byte) i, frequency[i]);
                pq.offer(node);
            }
        }
    }
    private void processNodes(){
        nodeCount = 0;
        while(pq.size() > 1){
            Node left = pq.poll();
            Node right = pq.poll();
            Node node = new Node(left.getFrequency() + right.getFrequency(), left, right);
            pq.offer(node);
            nodeCount++;
        }
        nodeCount++;
        root = pq.poll();
    }
    private void DFS(Node node, byte length, byte[] code){
        if(node.getLeft() == null && node.getRight() == null){
            BitWriter writer = new BitWriter();
            for(int i = 0; i <= length; i++){
                writer.addBits(code[i], (byte) 1);
            }
            List<Byte> listData = writer.getAllBytes();
            byte[] data = new byte[listData.size()];
            for(int i = 0; i < listData.size(); i++) data[i] = listData.get(i);
            codeTable[Byte.toUnsignedInt(node.getSymbol())] = new HuffmanCode(data, (byte)(length + 1));
            return;
        }
        code[length] = 0;
        DFS(node.left, (byte)(length + 1), code);
        code[length] = Byte.MIN_VALUE;
        DFS(node.right, (byte)(length + 1), code);
    }
    private void buildTable(){
        byte[] code = new byte[range];
        DFS(root, (byte) 0, code);
    }
}
