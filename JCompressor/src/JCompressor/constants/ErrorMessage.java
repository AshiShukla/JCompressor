package JCompressor.constants;

public enum ErrorMessage {
    UNKNOWN_FILE_EXCEPTION("Unknown exception occurred while handling file: %s"),
    INVALID_PATH("Invalid path: %s"),
    BYTE_READER_EXCEPTION("Byte reader exception: %s"),
    BYTE_WRITER_EXCEPTION("Byte writer exception: %s"),
    ERROR_CLOSING_FILE("An error occurred while closing file: %s"),
    ERROR_OPENING_FILE("An error occurred while opening file: %s"),
    ERROR_CREATING_FILE("An error occurred while creating file: %s"),
    ERROR_CREATING_DIRECTORY("An error occurred while creating directory: %s"),
    INVALID_BUFFER_SIZE("Invalid Buffer size: %s"),
    INVALID_INPUT("Invalid input. Try again.."),
    METADATA_EXCEPTION("Metadata not available."),
    CORRUPTED_FILE("Corrupted File");
    private String msg;
    ErrorMessage(String msg){
        this.msg = msg;
    }
    public String format(Object... args){
        return msg.formatted(args);
    }
    public String getMessage(){
        return this.msg;
    }
}
