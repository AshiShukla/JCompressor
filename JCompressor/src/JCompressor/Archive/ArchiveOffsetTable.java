package JCompressor.Archive;

import java.util.ArrayList;
import java.util.List;

public class ArchiveOffsetTable {
    protected List<Long> offsetTable;

    public ArchiveOffsetTable() {
        offsetTable = new ArrayList<>();
    }

    public void addOffset(Long offsetAddress){
        offsetTable.add(offsetAddress);
    }
    public List<Long> getOffsetTable(){
        return offsetTable;
    }
}
