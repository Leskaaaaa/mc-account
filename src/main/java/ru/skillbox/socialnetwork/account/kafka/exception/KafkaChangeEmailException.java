package ru.skillbox.socialnetwork.account.kafka.exception;

public class KafkaChangeEmailException extends RuntimeException {
    public KafkaChangeEmailException(String message) {
        super(message);
    }
}
