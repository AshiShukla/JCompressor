package JCompressor.ui;

public class Progress {
    private long totalWork;
    private long completedWork;
    private final int barWidth;
    private final String completeBar;
    private final String incompletBar;
    public Progress(long totalWork){
        this.totalWork = totalWork;
        barWidth = 100;
        completeBar = "█";
        incompletBar = "░";
        render();
    }
    public void complete(long work){
        completedWork += work;
        render();
    }
    public void render(){
        double completedPercentage = (completedWork * 100.0d) / totalWork;
        int completedBars = (int) (barWidth * completedPercentage / 100.0d);
        String format = "\r[%s] %.1f%%";
        System.out.print(String.format(format, completeBar.repeat(completedBars) + incompletBar.repeat(barWidth - completedBars), completedPercentage));
    }
}
