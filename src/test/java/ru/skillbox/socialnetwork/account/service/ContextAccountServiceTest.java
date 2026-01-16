package ru.skillbox.socialnetwork.account.service;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.skillbox.socialnetwork.account.client.auth.UserDataDetails;
import ru.skillbox.socialnetwork.account.dto.kafka.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.dto.request.AccountByFilterDto;
import ru.skillbox.socialnetwork.account.dto.request.AccountSearchDto;
import ru.skillbox.socialnetwork.account.dto.request.CreatedAccountRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@SpringBootTest
@ActiveProfiles(value = "DEV")
@Disabled("Не использовать при deploy и пуше коммита")
public class ContextAccountServiceTest {

    @Autowired
    private AccountService accountService;

    private UserRegisteredEvent userRegisteredEvent;

    @BeforeEach
    void userRegisteredEventInitialize() {
        userRegisteredEvent = new UserRegisteredEvent(
                UUID.randomUUID(),
                "aleksei.rvaaaas@mail.ru",
                "Aleksei22",
                "Rvachev22",
                LocalDateTime.now()
        );
    }

    @Test
    void kafkaRegistrationProcessTest() {
        accountService.createAccountAnEvent(userRegisteredEvent);
    }

    @Test
    void updateInfoAccountTest() {
        CreatedAccountRequest request = new CreatedAccountRequest(
                "Мага",
                "Мед",
                "79502314321",
                null,
                "sadfgsd",
                "Livny",
                "Russia",
                LocalDate.now(),
                null,
                "2"
        );

        UserDataDetails user = new UserDataDetails() {
            @Override
            public UUID getUserId() {
                return UUID.fromString("d662e6d6-b041-4bfd-9f24-a9c6c01d6089");
            }

            @Override
            public String getEmail() {
                return "aleksei.rva@mail.ru";
            }
        };

        accountService.updateAccount(request, user);
    }

    @Test
    void searchAccountsByFilter() {
        AccountSearchDto accountSearchDto = new AccountSearchDto(
                null, null, null, null, null,
                null, null, null, null, null,
                6, 0
        );

        AccountByFilterDto accountByFilterDto = new AccountByFilterDto(
                accountSearchDto,
                10,
                0
        );

        var accountDto = accountService.searchAccountsByFilter(accountByFilterDto);
        log.info(accountDto.getContent().toString());
        System.out.println(accountDto.getContent());
    }
}
