package ru.skillbox.socialnetwork.account.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.account.dto.kafka.BirthDateNotificationEvent;

//@Service
@RequiredArgsConstructor
public class KafkaProducer {

    @Value("${topic.notification-producer}")
    private String notificationTopic;

    public final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendBirthdayNotification(BirthDateNotificationEvent event) {
        kafkaTemplate.send(notificationTopic, event.getUserId(), event);
    }

}
