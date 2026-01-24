package ru.skillbox.socialnetwork.account.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import ru.skillbox.socialnetwork.account.client.auth.UserDataDetails;
import ru.skillbox.socialnetwork.account.controller.exception.AccountAlreadyExistsException;
import ru.skillbox.socialnetwork.account.controller.exception.AccountBlockedException;
import ru.skillbox.socialnetwork.account.controller.exception.AccountNotFoundException;
import ru.skillbox.socialnetwork.account.dto.kafka.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.dto.kafka.UserUpdateEmailEvent;
import ru.skillbox.socialnetwork.account.dto.request.AccountByFilterDto;
import ru.skillbox.socialnetwork.account.dto.request.AccountSearchDto;
import ru.skillbox.socialnetwork.account.dto.request.CreatedAccountRequest;
import ru.skillbox.socialnetwork.account.dto.response.AccountDto;
import ru.skillbox.socialnetwork.account.controller.exception.AccountException;
import ru.skillbox.socialnetwork.account.mapper.AccountInfoMapper;
import ru.skillbox.socialnetwork.account.mapper.AccountMapper;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.model.AccountInfo;
import ru.skillbox.socialnetwork.account.repository.AccountInfoRepository;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;
import ru.skillbox.socialnetwork.account.repository.AccountSpecification;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountInfoRepository accountInfoRepository;
    private final AccountInfoMapper accountInfoMapper;
    private final AccountMapper accountMapper;

    @Override
    public AccountDto updateAccount(CreatedAccountRequest dto, UserDataDetails user) {
        Account account = accountRepository.findById(user.getUserId())
                .orElseThrow(() -> new AccountNotFoundException("Аккаунт не найден!"));

        AccountInfo accountInfo = account.getAccountInfo();

        if (accountInfo == null)
            throw new AccountException("Информация об аккаунте отсутствует!");

        accountInfoMapper.updateEntity(accountInfo, dto);
        accountInfoRepository.save(accountInfo);

        return accountMapper.toDto(account);
    }

    @Override
    public String deleteAccountById(UUID userId) {
        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new AccountNotFoundException("Аккаунт с таким id не найден!"));

        account.setIsDeleted(true);
        accountRepository.save(account);

        return "Аккаунт успешно удален";
    }

    @Override
    public void blockedAccountById(UUID id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Аккаунт не найден!"));

        if (account.getIsBlocked())
            throw new AccountBlockedException("Аккаунт уже заблокирован!");

        account.setIsBlocked(true);
        accountRepository.save(account);
    }

    @Override
    public void unblockedAccountById(UUID id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Аккаунт не найден!"));

        if (!account.getIsBlocked())
            throw new AccountBlockedException("Аккаунт не заблокирован!");

        account.setIsBlocked(false);
        accountRepository.save(account);
    }

    @Override
    public Page<AccountDto> getAllAccounts(Pageable pageable) {
        return accountRepository.findAll(pageable)
                .map(accountMapper::toDto);
    }

    @Override
    @Transactional
    public AccountDto createAccount(CreatedAccountRequest dto, UserDataDetails user) {
        if (accountRepository.existsById(user.getUserId()))
            throw new AccountAlreadyExistsException("Аккаунт уже существует!");

        Account account = accountMapper.toEntity(dto, user);

        accountRepository.save(account);
        return accountMapper.toDto(account);
    }

    @Override
    public Page<AccountDto> searchAccountsByFilter(AccountByFilterDto request) {
        Pageable pageable = PageRequest.of(request.getPageNumber(), request.getPageSize());
        Specification<Account> specification = AccountSpecification.byRequest(request.getAccountSearchDto());
        return accountRepository.findAll(specification, pageable)
                .map(accountMapper::toDto);
    }

    @Override
    public List<AccountDto> getAccountByIds(List<UUID> ids) {
        if (ids.isEmpty())
            return List.of();

        List<Account> accounts = accountRepository.findAllById(ids);
        return accountMapper.toDtoList(accounts);
    }

    @Override
    public AccountDto getAccountById(UUID id) {
        Account account = accountRepository.findById(id)
                .orElse(null);

        if (account == null)
            throw new AccountNotFoundException("Аккаунт с таким id не найден!");

        return accountMapper.toDto(account);
    }

    @Override
    public Page<AccountDto> searchAccountsByFilter(AccountSearchDto request, Pageable pageable) {
        Specification<Account> specification = AccountSpecification.byRequest(request);
        return accountRepository.findAll(specification, pageable)
                .map(accountMapper::toDto);
    }

    @Override
    public Page<AccountDto> getAllAccountByIds(List<UUID> ids, Pageable pageable) {
        return accountRepository.findAllByIdIn(ids, pageable)
                .map(accountMapper::toDto);
    }

    @Override
    @Transactional
    public void createAccountAnEvent(UserRegisteredEvent event) {
        Account account = accountMapper.toEntity(event);
        accountRepository.save(account);
    }

    @Override
    @Transactional
    public void changeAccountEmailAnEvent(UserUpdateEmailEvent event) {
        Account account = accountRepository.findById(event.getUserId())
                .orElseThrow(() -> new AccountNotFoundException("Аккаунт не найден!"));

        account.setEmail(event.getNewEmail());
        account.setUpdatedOn(event.getChangedAt());

        accountRepository.save(account);
    }
}
