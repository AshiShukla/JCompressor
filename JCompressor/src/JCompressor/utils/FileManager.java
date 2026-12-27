package JCompressor.utils;

import JCompressor.constants.ErrorMessage;
import JCompressor.exceptions.FileException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Stream;

public class FileManager {
    public static Path getPath(String p){
        Path path = Path.of(p);
        if(!isExist(path)) throw new FileException(ErrorMessage.INVALID_PATH.format(path));
        return path;
    }
    public static boolean isExist(Path path){
        return Files.exists(path);
    }
    public static boolean isFile(Path path){
        return Files.isRegularFile(path);
    }
    public static boolean isDirectory(Path path){
        return Files.isDirectory(path);
    }
    public static Path getAbsolutePath(Path path){
        return path.toAbsolutePath();
    }
    public static Path getRelativePath(Path source, Path destination){
        return source.relativize(destination);
    }
    public static Path getParentPath(Path path){
        return path.getParent();
    }
    public static String getFileName(Path path){
        return path.getFileName().toString();
    }
    public static long getFileSize(Path path) {
        try {
            return Files.size(path);
        } catch (IOException e) {
            throw new FileException(ErrorMessage.UNKNOWN_FILE_EXCEPTION.format(e));
        }
    }
    public static long getPathSize(Path path)  throws FileException{
        try(Stream<Path> paths = Files.walk(path)){
            return  paths
                    .filter(FileManager::isFile)
                    .map(FileManager::getFileSize)
                    .reduce(0L, Long::sum);
        }catch (IOException e) {
            throw new FileException(ErrorMessage.UNKNOWN_FILE_EXCEPTION.format(e));
        }

    }
    public static File getFile(Path path){
        return new File()
                .setName(getFileName(path))
                .setFile(isFile(path))
                .setAbsolutePath(getAbsolutePath(path))
                .setRelativePath(getRelativePath(path, getParentPath(path)));
    }
    public static List<File> getFiles(Path path) throws FileException {
        try(Stream<Path> paths = Files.walk(path, 1)){
            return  paths.map(p ->{
                        return new File()
                                .setName(getFileName(p))
                                .setFile(isFile(p))
                                .setAbsolutePath(getAbsolutePath(p))
                                .setRelativePath(getRelativePath(getParentPath(path), p));
                    })
                    .toList();
        } catch (IOException e) {
            throw new FileException(ErrorMessage.UNKNOWN_FILE_EXCEPTION.format(e));
        }
    }
    public static List<File> getAllFiles(Path path) throws FileException {
        try(Stream<Path> paths = Files.walk(path)){
            return  paths.map(p ->{
                        return new File()
                                .setName(getFileName(p))
                                .setFile(isFile(p))
                                .setAbsolutePath(getAbsolutePath(p))
                                .setRelativePath(getRelativePath(getParentPath(path), p));
                    })
                    .toList();
        } catch (IOException e) {
            throw new FileException(ErrorMessage.UNKNOWN_FILE_EXCEPTION.format(e));
        }
    }
    public static Path resolvePath(Path source, String destination){
        return source.resolve(destination);
    }
    public static File createFile(Path path){
        try {
            if(isExist(path)) Files.delete(path);
            Files.createFile(path);
            return getFile(path);
        } catch (IOException e) {
            System.out.println(e);
            throw new FileException(ErrorMessage.ERROR_CREATING_FILE.format(e));
        }
    }
    public static File createDir(Path path){
        try {
            if(isExist(path)) Files.delete(path);
            Files.createDirectory(path);
            return getFile(path);
        } catch (IOException e) {
            System.out.println(e);
            throw new FileException(ErrorMessage.ERROR_CREATING_FILE.format(e));
        }
    }
}
