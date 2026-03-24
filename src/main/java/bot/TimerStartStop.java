package bot;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.Map;
import java.util.concurrent.*;

public class TimerStartStop {
    private final ScheduledExecutorService scheduler = new ScheduledThreadPoolExecutor(1);
    private final Map<Long, ScheduledFuture<?>> timers = new ConcurrentHashMap<>();

    private Map<Long, TimerPhase> phases = new ConcurrentHashMap<>();
    private Map<Long, Long> phaseStartTime = new ConcurrentHashMap<>();
    private Map<Long, Long> totalWorkTime = new ConcurrentHashMap<>();
    private Map<Long, Long> totalRestTime = new ConcurrentHashMap<>();
    private final TelegramClient client;

    public TimerStartStop(TelegramClient client) {
        this.client = client;
    }

    public void startTimer(Long chatId) {
        if (timers.containsKey(chatId)) return;

        phases.put(chatId, TimerPhase.WORK);
        phaseStartTime.put(chatId, System.currentTimeMillis() / 60000);
        totalWorkTime.putIfAbsent(chatId, 0L);
        totalRestTime.putIfAbsent(chatId, 0L);

        sendMessage(chatId, "The timer has started! Let's get to work!");

        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(
                () -> switchPhase(chatId),
                phases.get(chatId).getDuration(),
                phases.get(chatId).getDuration(),
                TimeUnit.SECONDS
        );
        timers.put(chatId, future);
    }

    public void switchPhase(Long chatId) {
        long now = System.currentTimeMillis() / 60000;
        TimerPhase current = phases.get(chatId);
        long start = phaseStartTime.get(chatId);
        long elapsed = now - start;

        if (current == TimerPhase.WORK) {
            totalWorkTime.merge(chatId, elapsed, Long::sum);
            phases.put(chatId, TimerPhase.BREAK);
            sendMessage(chatId, " It's time to work!");

        } else {
            totalRestTime.merge(chatId, elapsed, Long::sum);
            phases.put(chatId, TimerPhase.WORK);
            sendMessage(chatId, " It's time to rest!");

        }

        phaseStartTime.put(chatId, now);
    }

    public void stopTimer(Long chatId) {
        ScheduledFuture<?> future = timers.remove(chatId);
        if (future == null) {
            return;
        }

        future.cancel(false);

        Long now = System.currentTimeMillis() / 60000;
        TimerPhase phase = phases.get(chatId);
        Long start = phaseStartTime.get(chatId);
        long elapsedWork = 0L;
        long elapsedRest = 0L;

        if (phase == TimerPhase.WORK && start != null) {
            elapsedWork = now - start;
            totalWorkTime.merge(chatId, elapsedWork, Long::sum);
        }
        if (phase == TimerPhase.BREAK && start != null) {
            elapsedRest = now - start;
            totalRestTime.merge(chatId, elapsedRest, Long::sum);
        }

        phases.remove(chatId);
        phaseStartTime.remove(chatId);

        String text = " Stopped." +
                "\nWork time: " +
                (totalWorkTime.getOrDefault(chatId, 0L)) + " min"
                + "\nRest time: " +
                (totalRestTime.getOrDefault(chatId, 0L)) + " min";

        totalWorkTime.remove(chatId);
        totalRestTime.remove(chatId);

        sendMessage(chatId, text);
    }

    public void statTimer(Long chatId) {
        Long start = phaseStartTime.get(chatId);
        if (start == null) {
            return;
        }

        Long now = System.currentTimeMillis() / 60000;
        Long elapsed = now - start;
        Long spentOnWork = totalWorkTime.getOrDefault(chatId, 0L);
        Long spentOnRest = totalRestTime.getOrDefault(chatId, 0L);


        if (phases.get(chatId) == TimerPhase.WORK) {
            spentOnWork += elapsed;
        }
        if (phases.get(chatId) == TimerPhase.BREAK) {
            spentOnRest += elapsed;
        }
        long workPeriods = spentOnWork / (phases.get(chatId).getDuration());
        long restPeriods = spentOnRest / (phases.get(chatId).getDuration());
        String text = """   
                Stats:
                Work time: %s
                Rest time: %s
                Work period: %s
                Rest period: %s
                """.formatted(spentOnWork,
                spentOnRest,
                workPeriods,
                restPeriods);

        sendMessage(chatId, text);
    }

    public void sendMessage(Long chatId, String text) {
        SendMessage sendMessage = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build();

        try {
            client.execute(sendMessage);
        } catch (TelegramApiException e) {
            System.err.println("Failed to send message");
            e.printStackTrace();
        }
    }
}