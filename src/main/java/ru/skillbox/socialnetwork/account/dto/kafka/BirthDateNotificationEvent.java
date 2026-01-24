package ru.skillbox.socialnetwork.account.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class BirthDateNotificationEvent {

    private String authorId;

    private String userId;

    private NotificationType notificationType;

    private String content;

}
