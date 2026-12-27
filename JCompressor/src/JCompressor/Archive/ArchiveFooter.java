package JCompressor.Archive;

public class ArchiveFooter {
    private int checksum; //CRC32
    private long archiveSize;
    private static final int FOOTER_SIZE;
    static{
        FOOTER_SIZE = 12;
    }
    public ArchiveFooter(){}
    public ArchiveFooter(int checksum, long archiveSize) {
        this.checksum = checksum;
        this.archiveSize = archiveSize;
    }

    public int getChecksum() {
        return checksum;
    }

    public long getArchiveSize() {
        return archiveSize;
    }

    public static int getFOOTER_SIZE() {
        return FOOTER_SIZE;
    }

    public ArchiveFooter setChecksum(int checksum) {
        this.checksum = checksum;
        return this;
    }

    public ArchiveFooter setArchiveSize(long archiveSize) {
        this.archiveSize = archiveSize;
        return this;
    }
}
