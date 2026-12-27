package JCompressor.Archive;

import JCompressor.algorithms.Algorithm;
import JCompressor.utils.File;
import JCompressor.utils.FileManager;

import java.nio.file.Path;
import java.util.List;

public class ArchiveConfig {
    protected final String EXTENSION = ".jcmp";
    protected Path source;
    protected Path destination;
    protected String algorithm;
    protected boolean compress;
    public ArchiveConfig(Path source, Path destination, boolean compress){
        this.source = source;
        this.destination = destination;
        this.compress = compress;
    }
    public ArchiveConfig(Path source, Path destination, String algorithm, boolean compress){
        this(source, destination, compress);
        this.algorithm = algorithm;
    }
}
