package ru.skillbox.socialnetwork.account.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class ErrorMessageResponse {

    @Schema(description = "Описание ошибки", example = "Account not found")
    private String message;

    @Schema(description = "Дата и время ошибки", example = "10-01-2024 15:30:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime timestamp = LocalDateTime.now();

    public ErrorMessageResponse(String message) {
        this.message = message;
    }

}
