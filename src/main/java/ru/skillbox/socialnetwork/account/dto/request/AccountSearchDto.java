package ru.skillbox.socialnetwork.account.dto.request;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record AccountSearchDto(
        List<UUID> ids,
        String author,
        String firstName,
        String lastName,
        LocalDateTime birthDateFrom,
        LocalDateTime birthDateTo,
        String city,
        String country,
        Boolean isBlocked,
        Boolean isDeleted,
        Integer ageTo,
        Integer ageFrom
) {

}
