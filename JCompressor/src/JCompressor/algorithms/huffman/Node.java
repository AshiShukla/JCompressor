package JCompressor.algorithms.huffman;

import java.io.Serializable;

public class Node implements Serializable {
    private byte symbol;
    private long frequency;
    protected Node left, right;
    public Node(long frequency){
        this.frequency = frequency;
    }
    public Node(byte symbol, long frequency){
        this.symbol = symbol;
        this.frequency = frequency;
    }
    public Node(long frequency, Node left, Node right){
        this.symbol = symbol;
        this.frequency = frequency;
        this.left = left;
        this.right = right;
    }

    public byte getSymbol() {
        return symbol;
    }

    public Node setSymbol(byte symbol) {
        this.symbol = symbol;
        return this;
    }

    public long getFrequency() {
        return frequency;
    }

    public Node setFrequency(long frequency) {
        this.frequency = frequency;
        return this;
    }

    public Node getLeft() {
        return left;
    }

    public Node setLeft(Node left) {
        this.left = left;
        return this;
    }

    public Node getRight() {
        return right;
    }

    public Node setRight(Node right) {
        this.right = right;
        return this;
    }
}
