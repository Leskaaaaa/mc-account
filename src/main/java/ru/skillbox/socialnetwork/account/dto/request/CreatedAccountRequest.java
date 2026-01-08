package ru.skillbox.socialnetwork.account.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Запрос на создание аккаунта пользователя")
public class CreatedAccountRequest {

    @Schema(description = "Имя пользователя", example = "Иван")
    private String firstName;

    @Schema(description = "Фамилия пользователя", example = "Иванов")
    private String lastName;

    @Schema(description = "Номер телефона", example = "+79991234567")
    private String phone;

    @Schema(description = "URL фотографии профиля")
    private String photo;

    @Schema(description = "Информация о пользователе")
    private String about;

    @Schema(description = "Город проживания", example = "Москва")
    private String city;

    @Schema(description = "Страна проживания", example = "Россия")
    private String country;

    @Schema(description = "Дата рождения", example = "1995-08-21")
    private LocalDate birthDate;

    @Schema(description = "Имя файла фотографии", example = "avatar.jpg")
    private String photoName;

    @Schema(description = "Эмодзи-статус пользователя", example = "😊")
    private String emojiStatus;
}
