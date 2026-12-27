package JCompressor.ui;

import JCompressor.Archive.ArchiveConfig;
import JCompressor.Archive.Compressor;

import java.nio.file.Path;
import java.util.List;

import JCompressor.Archive.Decompressor;
import picocli.CommandLine;
import picocli.CommandLine.*;

@Command(
        name = "jcmp",
        description = "JCMP Compressor",
        version = "1.0",
        mixinStandardHelpOptions = true
)
public class Console implements Runnable{
    private List<String> operations = List.of("compress", "decompress");
    private List<String> algorithms = List.of("huffman");
    @Parameters(
            index = "0",
            description = "Tool>"
    )
    public String tool;
    @Parameters(
            index = "1",
            description = "Operation <Compress|Decompress>"
    )
    public String opeartion;
    @Option(
            names = {"-s", "-source"},
            description = "File path",
            required = true
    )
    public Path source;
    @Option(
            names = {"-d", "-destination"},
            description = "File path",
            required = true
    )
    public Path destination;
    @Option(
            names = {"-a", "-algo"},
            description = "Algorithm <Huffman>"
    )
    public String algorithm;
    @Override
    public void run() {
        if (!operations.contains(opeartion.toLowerCase())) {
            throw new CommandLine.ParameterException(
                    new CommandLine(this),
                    "Invalid operation. Allowed: compress, decompress"
            );
        }
        if (opeartion.equalsIgnoreCase("compress") &&
                (
                    algorithm == null ||
                    algorithm.isBlank() ||
                    !algorithms.contains(algorithm.toLowerCase())
                )
        ){
            throw new CommandLine.ParameterException(
                    new CommandLine(this),
                        "Invalid algorithm. Allowed: huffman"
            );
        }
        if(opeartion.equalsIgnoreCase("compress")) {
            ArchiveConfig config = new ArchiveConfig(source, destination, algorithm, true);
            Compressor compressor = new Compressor(config);
            compressor.compress();
        }
        else {
            ArchiveConfig config = new ArchiveConfig(source, destination, algorithm, false);
            Decompressor decompressor = new Decompressor(config);
            decompressor.decompress();
        }
    }
    public void start(String[] args){
        int exitCode = new CommandLine(new Console()).execute(args);
        System.exit(exitCode);
    }
}
