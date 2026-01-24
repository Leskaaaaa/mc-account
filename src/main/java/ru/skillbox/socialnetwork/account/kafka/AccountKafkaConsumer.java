package ru.skillbox.socialnetwork.account.kafka;

import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.account.controller.exception.AccountNotFoundException;
import ru.skillbox.socialnetwork.account.dto.kafka.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.dto.kafka.UserUpdateEmailEvent;
import ru.skillbox.socialnetwork.account.kafka.exception.KafkaChangeEmailException;
import ru.skillbox.socialnetwork.account.kafka.exception.KafkaRegistrationAccountException;
import ru.skillbox.socialnetwork.account.service.AccountService;

@Slf4j
@RequiredArgsConstructor
@Service
public class AccountKafkaConsumer {

    private final AccountService accountService;

    /**
     * Создает аккаунт по ивенту REGISTER_TOP, который инициирует auth-сервис в эндпоинте /register
     * @param record - параметр хранящий тело ивента
     */
    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 60000),
            exclude = {
                    ConstraintViolationException.class,
                    KafkaRegistrationAccountException.class
            }
    )
    @KafkaListener(
            topics = "REGISTER_TOP",
            groupId = "account_service",
            containerFactory = "userRegisteredKafkaListenerContainerFactory"
    )
    public void consumeAccountCreate(ConsumerRecord<String, UserRegisteredEvent> record) {
        UserRegisteredEvent event = record.value();

        if (event == null) {
            log.error("Null event. topic={}, partition={}, offset={}, key={}",
                    record.topic(), record.partition(), record.offset(), record.key());
            throw new KafkaRegistrationAccountException("При регистрации пользователя произошла ошибка!");
        }

        accountService.createAccountAnEvent(event);

        log.info("Account created! email={}, userId={}, firstName={}, secondName={}",
                event.getEmail(), event.getUserId(), event.getFirstName(), event.getLastName());
    }

    /**
     * Обновляет email у аккаунта по ивенту ACCOUNT_CHANGES, который инициализирует auth-сервис в эндпоинте /change-email-link
     * @param record - параметр хранящий тело ивента
     */
    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 60000),
            exclude = {
                    ConstraintViolationException.class,
                    KafkaChangeEmailException.class,
                    AccountNotFoundException.class
            }
    )
    @KafkaListener(
            topics = "ACCOUNT_CHANGES",
            groupId = "account_service",
            containerFactory = "userUpdateEmailEventConcurrentKafkaListenerContainerFactory"
    )
    public void consumeAccountChangeEmail(ConsumerRecord<String, UserUpdateEmailEvent> record) {
        UserUpdateEmailEvent event = record.value();

        if (event == null) {
            log.error("Null event. topic={}, partition={}, offset={}, key={}",
                    record.topic(), record.partition(), record.offset(), record.key());
            throw new KafkaChangeEmailException("При обновлении email'а пользователя произошла ошибка!");
        }

        accountService.changeAccountEmailAnEvent(event);

        log.info("Account email updated! email={}, userId={}, changedAt={}",
                event.getNewEmail(), event.getUserId(), event.getChangedAt());
    }

    /**
     * Обработчик сообщений, которые "умерли" после всех retry
     * @param record - оригинальное сообщение из Kafka
     * @param exceptionMassage - сообщение, из-за которого упала Kafka
     */
    @DltHandler
    public void dtlConsume(
            ConsumerRecord<String, UserRegisteredEvent> record,
            @Header(KafkaHeaders.EXCEPTION_MESSAGE) String exceptionMassage
    ) {
        log.error("DLT message. topic={}, partition={}, offset={}, key={}, payload={}, exceptionMessage={}",
                record.topic(), record.partition(), record.offset(), record.key(), record.value(), exceptionMassage);
    }
}
