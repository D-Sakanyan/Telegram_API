import bot.Pomodoro;
import bot.TimerStartStop;
import config.Config;
import config.ConfigReader;
import config.ConfigReaderEnviroment;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class Main {
    public static void main(String[] args) {
        ConfigReader configReader = new ConfigReaderEnviroment();
        Config config = configReader.read();
        TelegramClient telegramClient = new OkHttpTelegramClient(config.botApiToken());
        TimerStartStop timerStartStop = new TimerStartStop(telegramClient);

        try (TelegramBotsLongPollingApplication botsApplication = new TelegramBotsLongPollingApplication()) {
            botsApplication.registerBot(config.botApiToken(), new Pomodoro(telegramClient,timerStartStop));
            Thread.currentThread().join();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}