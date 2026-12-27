package JCompressor.utils;

import java.nio.file.Path;

public class File {
    private String name;
    private Path absolutePath;
    private Path relativePath;
    private boolean isFile;

    public String getName() {
        return name;
    }

    public File setName(String name) {
        this.name = name;
        return this;
    }

    public Path getAbsolutePath() {
        return absolutePath;
    }

    public File setAbsolutePath(Path absolutePath) {
        this.absolutePath = absolutePath;
        return this;
    }

    public Path getRelativePath() {
        return relativePath;
    }

    public File setRelativePath(Path relativePath) {
        this.relativePath = relativePath;
        return this;
    }

    public boolean isFile() {
        return isFile;
    }

    public File setFile(boolean file) {
        isFile = file;
        return this;
    }

    public long getSize() {
        return FileManager.getFileSize(absolutePath);
    }
}
