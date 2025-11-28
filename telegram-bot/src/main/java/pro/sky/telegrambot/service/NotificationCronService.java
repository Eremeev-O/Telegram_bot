package pro.sky.telegrambot.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Iterator;
import java.util.List;

@Service
public class NotificationCronService extends NotificationOutService{
    private final NotificationTaskRepository notificationTaskRepository;

    public NotificationCronService(NotificationTaskRepository notificationTaskRepository) {
        this.notificationTaskRepository = notificationTaskRepository;
    }

    @Scheduled(fixedDelay = 60_000L)
    public void run() {
        LocalDateTime localDateTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        List<NotificationTask> list = notificationTaskRepository.findByDt(localDateTime);
        Iterator<NotificationTask> iterator = list.iterator();
        while (iterator.hasNext()) {
            NotificationTask notTsk = iterator.next();
            if (notTsk.getDt() != null) {
                toTelegram(notTsk.getChatId(), notTsk.getMessage());
            }
        }
    }
}
