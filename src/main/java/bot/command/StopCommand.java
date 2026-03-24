package bot.command;

import bot.TimerStartStop;
import org.telegram.telegrambots.meta.api.objects.Update;

public class StopCommand implements Command {
    private TimerStartStop timerStartStop;

    public StopCommand(TimerStartStop timerStartStop) {
        this.timerStartStop = timerStartStop;
    }

    @Override
    public void execute(Update update) {
        timerStartStop.stopTimer(update.getMessage().getChatId());
    }
}
