package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.model.Update;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NotificationInService extends NotificationOutService{

    private final NotificationTaskRepository notificationTaskRepository;

    public NotificationInService(NotificationTaskRepository notificationTaskRepository) {
        this.notificationTaskRepository = notificationTaskRepository;
    }

    public void messageIn(Update updates) {
        String regex = "(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)";
        Pattern pattern = Pattern.compile(regex);
        String mess = updates.message().text();
        Matcher matcher = pattern.matcher(mess);

        if (matcher.matches()) {
            String dateTime = matcher.group(1);
            String newMessage = matcher.group(3);
            LocalDateTime lDateTime = LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
            Long chatId = updates.message().chat().id();
            NotificationTask dataInTelegramm = new NotificationTask(chatId, newMessage, lDateTime);
            notificationTaskRepository.save(dataInTelegramm);
        }

        if (updates.message().text().equals("/start")) {
            long chatId = updates.message().chat().id();
            toTelegram(chatId, "Великий и могучий приветствует тебя, Засранец!");
        }
    }

}
