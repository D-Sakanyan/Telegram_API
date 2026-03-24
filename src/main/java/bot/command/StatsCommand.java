package bot.command;

import bot.TimerStartStop;
import org.telegram.telegrambots.meta.api.objects.Update;

public class StatsCommand implements Command {
    private final TimerStartStop timerStartStop;

    public StatsCommand(TimerStartStop timerStartStop) {
        this.timerStartStop = timerStartStop;
    }

    @Override
    public void execute(Update update) {
        Long chatId = update.getMessage().getChatId();
        timerStartStop.statTimer(chatId);
    }
}
