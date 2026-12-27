package JCompressor.utils;

public class ConsoleWriter {
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static void writeText(String text){
        System.out.print(text);
    }
    public static void successMessage(String msg){
        writeText (GREEN + msg + RESET);
    }
    public static void  errorMessage(String msg){
        writeText( RED + msg + RESET);
    }
    public static void warningMessage(String msg){writeText ( YELLOW + msg + RESET);
    }
    public static void infoMessage(String msg){
        writeText( BLUE + msg + RESET);
    }
    public static void normalMessage(String msg){
        writeText(msg);
    }
}
