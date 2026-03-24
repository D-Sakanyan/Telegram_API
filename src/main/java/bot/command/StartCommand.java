package bot.command;

import bot.TimerStartStop;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class StartCommand implements Command {
    private final TelegramClient client;
    private TimerStartStop timerStartStop;

    public StartCommand(TelegramClient client, TimerStartStop timerStartStop) {
        this.client = client;
        this.timerStartStop = timerStartStop;
    }

    @Override
    public void execute(Update update) {
        Long chatId = update.getMessage().getChatId();
        timerStartStop.startTimer(chatId);
    }
}