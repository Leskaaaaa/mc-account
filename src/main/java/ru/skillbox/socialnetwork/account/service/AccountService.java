package ru.skillbox.socialnetwork.account.service;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;
import ru.skillbox.socialnetwork.account.client.auth.UserDataDetails;
import ru.skillbox.socialnetwork.account.dto.kafka.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.dto.kafka.UserUpdateEmailEvent;
import ru.skillbox.socialnetwork.account.dto.request.CreatedAccountRequest;
import ru.skillbox.socialnetwork.account.dto.response.AccountDto;
import ru.skillbox.socialnetwork.account.dto.request.AccountByFilterDto;
import ru.skillbox.socialnetwork.account.dto.request.AccountSearchDto;

import java.util.List;
import java.util.UUID;

@Validated
public interface AccountService {

    /**
     * Обновляет данные аккаунта.
     * Используется для изменения профиля пользователя.
     *
     * @param dto DTO с обновляемыми данными аккаунта
     * @return обновлённый аккаунт
     */
    AccountDto updateAccount(CreatedAccountRequest dto, UserDataDetails user);

    /**
     * Удаляет аккаунт пользователя по его идентификатору.
     *
     * @param userId идентификатор пользователя
     * @return сообщение о результате удаления
     */
    String deleteAccountById(UUID userId);

    /**
     * Возвращает список аккаунтов по списку идентификаторов.
     *
     * @param ids список UUID аккаунтов
     * @return список найденных аккаунтов
     */
    List<AccountDto> getAccountByIds(List<UUID> ids);

    /**
     * Возвращает аккаунт по идентификатору.
     *
     * @param id UUID аккаунта
     * @return найденный аккаунт
     */
    AccountDto getAccountById(UUID id);

    /**
     * Возвращает страницу аккаунтов по списку идентификаторов.
     *
     * @param ids список UUID аккаунтов
     * @param pageable параметры пагинации
     * @return страница аккаунтов
     */
    Page<AccountDto> getAllAccountByIds(List<UUID> ids, Pageable pageable);

    /**
     * Поиск аккаунтов по расширенному фильтру без явной пагинации.
     *
     * @param request DTO с параметрами фильтрации
     * @return страница найденных аккаунтов
     */
    Page<AccountDto> searchAccountsByFilter(AccountByFilterDto request);

    /**
     * Поиск аккаунтов по фильтру с поддержкой пагинации и сортировки.
     *
     * @param request DTO с параметрами поиска
     * @param pageable параметры пагинации
     * @return страница найденных аккаунтов
     */
    Page<AccountDto> searchAccountsByFilter(AccountSearchDto request, Pageable pageable);

    /**
     * Создаёт новый аккаунт пользователя.
     *
     * @param dto данные для создания аккаунта
     * @param user данные авторизованного пользователя
     * @return созданный аккаунт
     */
    AccountDto createAccount(CreatedAccountRequest dto, UserDataDetails user);

    /**
     * Возвращает страницу всех аккаунтов.
     *
     * @param pageable параметры пагинации
     * @return страница аккаунтов
     */
    Page<AccountDto> getAllAccounts(Pageable pageable);

    /**
     * Блокирует аккаунт по идентификатору.
     *
     * @param id UUID аккаунта
     */
    void blockedAccountById(UUID id);

    /**
     * Разблокирует аккаунт по идентификатору.
     *
     * @param id UUID аккаунта
     */
    void unblockedAccountById(UUID id);

    /**
     * Создаёт аккаунт на основе события регистрации пользователя (Kafka).
     *
     * @param event событие регистрации пользователя
     */
    void createAccountAnEvent(@Valid UserRegisteredEvent event);

    /**
     * Обновляет email аккаунта на основе события обновления email (Kafka).
     *
     * @param event событие обновление email аккаунта
     */
    void changeAccountEmailAnEvent(@Valid UserUpdateEmailEvent event);

}
