package bot.command;

import bot.TimerStartStop;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.HashMap;
import java.util.Map;

public class CommandDispatcher {
    private final Map<String, Command> commandMap = new HashMap<>();
    private final TimerStartStop timerStartStop;

    public CommandDispatcher(TelegramClient telegramClient) {
        this.timerStartStop = new TimerStartStop(telegramClient);
        commandMap.put("/start_pomo", new StartCommand(telegramClient, timerStartStop));
        commandMap.put("/stop", new StopCommand(timerStartStop));
        commandMap.put("/stats", new StatsCommand(timerStartStop));
    }

    public void dispatch(String commandText, Update update) {
        Command command = commandMap.get(commandText.split("\\s")[0].toLowerCase());
        if (command != null) {
            command.execute(update);
        } else {
            System.out.printf("Command %s not found%n", commandText);
        }
    }
}
