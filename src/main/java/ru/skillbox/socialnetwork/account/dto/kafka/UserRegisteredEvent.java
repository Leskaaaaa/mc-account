package ru.skillbox.socialnetwork.account.dto.kafka;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserRegisteredEvent {

    private UUID userId;

    @Email(message = "Некорректный формат email'а")
    private String email;

    private String firstName;

    private String lastName;

    private LocalDateTime registeredAt;
}
