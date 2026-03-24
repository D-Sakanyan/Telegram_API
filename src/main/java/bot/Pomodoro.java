package bot;

import bot.command.CommandDispatcher;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class Pomodoro implements LongPollingSingleThreadUpdateConsumer {
    private final TelegramClient telegramClient;
    private final CommandDispatcher commandDispatcher;
    private final TimerStartStop timerStartStop;

    public Pomodoro(TelegramClient telegramClient, TimerStartStop timerStartStop) {
        this.telegramClient = telegramClient;
        this.commandDispatcher = new CommandDispatcher(telegramClient);
        this.timerStartStop = timerStartStop;
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            System.out.println("There is not text in message!");
            return;
        }

        String commandText = update.getMessage().getText().stripLeading();

        if (commandText.startsWith("/")) {
            commandDispatcher.dispatch(commandText, update);
            return;
        }
    }
}
