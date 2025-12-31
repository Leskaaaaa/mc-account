package ru.skillbox.socialnetwork.account.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountDto {

    @Schema(description = "Идентификатор аккаунта", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;

    @Schema(description = "Email пользователя", example = "user@mail.com")
    private String email;

    @Schema(description = "Имя пользователя", example = "Ivan")
    private String firstName;

    @Schema(description = "Фамилия пользователя", example = "Ivanov")
    private String lastName;

    @Schema(description = "Дата и время регистрации", example = "2024-01-01T10:15:30")
    private LocalDateTime registeredAt;

    @Schema(description = "Дата рождения", example = "1995-05-20")
    private LocalDate birthDate;

    @Schema(description = "Последнее время онлайн", example = "2024-01-10T18:45:00")
    private LocalDateTime lastOnlineTime;

    @Schema(description = "Дата создания записи", example = "2024-01-01T10:15:30")
    private LocalDateTime createdOn;

    @Schema(description = "Дата последнего обновления", example = "2024-01-10T12:00:00")
    private LocalDateTime updatedOn;

    @Schema(description = "Пользователь онлайн")
    private boolean isOnline;

    @Schema(description = "Аккаунт заблокирован")
    private boolean isBlocked;

    @Schema(description = "Аккаунт удалён")
    private boolean isDeleted;

    @Schema(description = "Номер телефона", example = "+79998887766")
    private String phone;

    @Schema(description = "URL фотографии профиля")
    private String photo;

    @Schema(description = "Информация о пользователе")
    private String about;

    @Schema(description = "Город", example = "Moscow")
    private String city;

    @Schema(description = "Страна", example = "Russia")
    private String country;

    @Schema(description = "Имя файла фотографии")
    private String photoName;

    @Schema(description = "Эмодзи-статус пользователя", example = "😎")
    private String emojiStatus;

}
