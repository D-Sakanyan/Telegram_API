package bot;

public enum TimerPhase {
    WORK(25),
    BREAK(25);

    private final int duration;

    TimerPhase(int duration) {
        this.duration = duration;
    }

    public int getDuration() {
        return duration;
    }
}
