package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);
    private final NotificationTaskRepository notificationTaskRepository;

    @Autowired
    private TelegramBot telegramBot;

    public TelegramBotUpdatesListener(NotificationTaskRepository notificationTaskRepository) {
        this.notificationTaskRepository = notificationTaskRepository;
    }

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        String regex = "(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)";
        Pattern pattern = Pattern.compile(regex);
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);
            String mess = update.message().text();
            Matcher matcher = pattern.matcher(mess);

            if (matcher.matches()) {
                String dateTime = matcher.group(1);
                String newMessage = matcher.group(3);
                LocalDateTime lDateTime = LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
                Long chatId = update.message().chat().id();
                NotificationTask dataInTelegramm = new NotificationTask(chatId, newMessage, lDateTime);
                notificationTaskRepository.save(dataInTelegramm);
            }

            if (update.message().text().equals("/start")) {
                long chatId = update.message().chat().id();
                telegramBot.execute(new SendMessage(chatId, "Великий и могучий приветствует тебя, Засранец!"));
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    @Scheduled(fixedDelay = 60_000L)
    public void run() {
        LocalDateTime localDateTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        List<NotificationTask> list = notificationTaskRepository.findByDt(localDateTime);
        Iterator<NotificationTask> iterator = list.iterator();
        while (iterator.hasNext()) {
            NotificationTask notTsk = iterator.next();
            if (notTsk.getDt() != null) {
                toTelega(notTsk.getChatId(), notTsk.getMessage());
            }
        }
    }

    public void toTelega(Long chatId, String message){
        SendResponse response = telegramBot.execute(new SendMessage(chatId, message));
        if (!response.isOk()) {
            System.out.println("Error : " + response.errorCode());
        }
    }
}
