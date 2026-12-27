package JCompressor.utils;

import java.util.InputMismatchException;
import java.util.Scanner;

public class ConsoleReader {
    private static final Scanner sc;
    static{
        sc = new Scanner(System.in);
    }
    private static void flush(){
        if(sc.hasNextLine()) sc.nextLine();
    }
    public static int getInt(){
        try {
            return sc.nextInt();
        }finally {
            flush();
        }
    }
    public static int getInt(String label){
        System.out.print(label);
        return getInt();
    }
    public static String getLine(){
        String input =  sc.nextLine();
        if(input.isBlank()) throw new InputMismatchException("No input.");
        return input;
    }
    public static String getLine(String label){
        System.out.print(label);
        return getLine();
    }
}
