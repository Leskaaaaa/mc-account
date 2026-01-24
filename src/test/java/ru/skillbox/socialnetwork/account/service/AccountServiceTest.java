//package ru.skillbox.socialnetwork.account.service;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageImpl;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.domain.Specification;
//import ru.skillbox.socialnetwork.account.client.auth.UserDataDetails;
//import ru.skillbox.socialnetwork.account.dto.request.AccountByFilterDto;
//import ru.skillbox.socialnetwork.account.dto.request.CreatedAccountRequest;
//import ru.skillbox.socialnetwork.account.dto.response.AccountDto;
//import ru.skillbox.socialnetwork.account.controller.exception.AccountException;
//import ru.skillbox.socialnetwork.account.mapper.AccountInfoMapper;
//import ru.skillbox.socialnetwork.account.mapper.AccountMapper;
//import ru.skillbox.socialnetwork.account.model.Account;
//import ru.skillbox.socialnetwork.account.model.AccountInfo;
//import ru.skillbox.socialnetwork.account.repository.AccountInfoRepository;
//import ru.skillbox.socialnetwork.account.repository.AccountRepository;
//
//import java.util.List;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayName("AccountService")
//class AccountServiceTest {
//
//    @Mock
//    private AccountRepository accountRepository;
//
//    @Mock
//    private AccountMapper accountMapper;
//
//    @Mock
//    private AccountInfoMapper accountInfoMapper;
//
//    @Mock
//    private AccountInfoRepository accountInfoRepository;
//
//    @InjectMocks
//    private AccountServiceImpl accountService;
//
//    private UUID id;
//    private Account account;
//    private AccountDto dto;
//
//    @BeforeEach
//    void setUp() {
//        id = UUID.randomUUID();
//        account = new Account();
//        account.setId(id);
//        account.setIsBlocked(false);
//        account.setIsDeleted(false);
//
//        dto = new AccountDto();
//        dto.setId(id);
//    }
//
//    @Test
//    @DisplayName("Обновляет аккаунт, если AccountInfo существует")
//    void shouldUpdateAccount_whenAccountInfoExists() {
//        // Arrange
//        CreatedAccountRequest request = new CreatedAccountRequest();
//        UserDataDetails user = mock(UserDataDetails.class);
//
//        AccountInfo accountInfo = new AccountInfo();
//        account.setAccountInfo(accountInfo);
//
//        when(user.getUserId()).thenReturn(id);
//        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
//        when(accountMapper.toDto(account)).thenReturn(dto);
//
//        // Act
//        AccountDto result = accountService.updateAccount(request, user);
//
//        // Assert
//        assertThat(result).isEqualTo(dto);
//        verify(accountInfoMapper).updateEntity(accountInfo, request);
//        verify(accountInfoRepository).save(accountInfo);
//    }
//
//    @Test
//    @DisplayName("Создаёт AccountInfo, если он отсутствует")
//    void shouldCreateAccountInfo_whenAccountInfoIsNull() {
//        // Arrange
//        CreatedAccountRequest request = new CreatedAccountRequest();
//        UserDataDetails user = mock(UserDataDetails.class);
//
//        account.setAccountInfo(null);
//
//        when(user.getUserId()).thenReturn(id);
//        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
//        when(accountMapper.toDto(account)).thenReturn(dto);
//
//        // Act
//        AccountDto result = accountService.updateAccount(request, user);
//
//        // Assert
//        assertThat(account.getAccountInfo()).isNotNull();
//        assertThat(account.getAccountInfo().getAccount()).isEqualTo(account);
//        assertThat(result).isEqualTo(dto);
//        verify(accountInfoMapper)
//                .updateEntity(any(AccountInfo.class), eq(request));
//        verify(accountInfoRepository)
//                .save(any(AccountInfo.class));
//    }
//
//    @Test
//    @DisplayName("Бросает исключение, если аккаунт не найден")
//    void shouldThrowExceptionInUpdateAccountMethod_whenAccountNotFound() {
//        // Arrange
//        CreatedAccountRequest request = new CreatedAccountRequest();
//        UserDataDetails user = mock(UserDataDetails.class);
//
//        when(user.getUserId()).thenReturn(id);
//        when(accountRepository.findById(id)).thenReturn(Optional.empty());
//
//        // Act + Assert
//        assertThatThrownBy(() -> accountService.updateAccount(request, user))
//                .isInstanceOf(AccountException.class)
//                .hasMessage("Аккаунт не найден!");
//        verifyNoInteractions(accountInfoMapper, accountInfoRepository);
//    }
//
//    @Test
//    @DisplayName("Помечает аккаунт как удалённый")
//    void shouldDeleteAccount_whenAccountExists() {
//        // Arrange
//        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
//        when(accountRepository.save(account)).thenReturn(account);
//
//        // Act
//        String result = accountService.deleteAccountById(id);
//
//        // Assert
//        assertThat(account.getIsDeleted()).isTrue();
//        assertThat(result).isEqualTo("Аккаунт успешно удален");
//        verify(accountRepository).findById(id);
//        verify(accountRepository).save(account);
//    }
//
//    @Test
//    @DisplayName("Бросает исключение, если аккаунт не найден")
//    void shouldThrowException_whenAccountNotFound_onDelete() {
//        // Arrange
//        when(accountRepository.findById(id)).thenReturn(Optional.empty());
//
//        // Act + Assert
//        assertThatThrownBy(() -> accountService.deleteAccountById(id))
//                .isInstanceOf(AccountException.class)
//                .hasMessage("Аккаунт с таким id не найден!");
//        verify(accountRepository).findById(id);
//        verify(accountRepository, never()).save(any());
//    }
//
//    @Test
//    @DisplayName("Блокирует аккаунт")
//    void shouldBlockAccount_whenNotBlocked() {
//        // Arrange
//        account.setIsBlocked(false);
//        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
//
//        // Act
//        accountService.blockedAccountById(id);
//
//        // Assert
//        assertThat(account.getIsBlocked()).isTrue();
//        verify(accountRepository).save(account);
//    }
//
//    @Test
//    @DisplayName("Бросает исключение, если аккаунт уже заблокирован")
//    void shouldThrowException_whenAccountAlreadyBlocked() {
//        // Arrange
//        account.setIsBlocked(true);
//        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
//
//        // Act + Assert
//        assertThatThrownBy(() -> accountService.blockedAccountById(id))
//                .isInstanceOf(AccountException.class)
//                .hasMessage("Аккаунт уже заблокирован!");
//        verify(accountRepository, never()).save(any());
//    }
//
//    @Test
//    @DisplayName("Бросает исключение, если аккаунт не найден при блокировке")
//    void shouldThrowException_whenAccountNotFound_onBlock() {
//        // Arrange
//        when(accountRepository.findById(id)).thenReturn(Optional.empty());
//
//        // Act + Assert
//        assertThatThrownBy(() -> accountService.blockedAccountById(id))
//                .isInstanceOf(AccountException.class)
//                .hasMessage("Аккаунт не найден!");
//    }
//
//    @Test
//    @DisplayName("Разблокирует аккаунт")
//    void shouldUnblockAccount_whenBlocked() {
//        // Arrange
//        account.setIsBlocked(true);
//        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
//
//        // Act
//        accountService.unblockedAccountById(id);
//
//        // Assert
//        assertThat(account.getIsBlocked()).isFalse();
//        verify(accountRepository).save(account);
//    }
//
//    @Test
//    @DisplayName("Бросает исключение, если аккаунт не заблокирован")
//    void shouldThrowException_whenAccountNotBlocked() {
//        // Arrange
//        account.setIsBlocked(false);
//        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
//
//        // Act + Assert
//        assertThatThrownBy(() -> accountService.unblockedAccountById(id))
//                .isInstanceOf(AccountException.class)
//                .hasMessage("Аккаунт не заблокирован!");
//        verify(accountRepository, never()).save(any());
//    }
//
//    @Test
//    @DisplayName("Возвращает страницу аккаунтов")
//    void shouldReturnPageOfAccounts() {
//        // Arrange
//        Pageable pageable = PageRequest.of(0, 10);
//        Page<Account> accountPage =
//                new PageImpl<>(List.of(account), pageable, 1);
//
//        when(accountRepository.findAll(pageable)).thenReturn(accountPage);
//        when(accountMapper.toDto(account)).thenReturn(dto);
//
//        // Act
//        Page<AccountDto> result = accountService.getAllAccounts(pageable);
//
//        // Assert
//        assertThat(result.getContent()).containsExactly(dto);
//        verify(accountRepository).findAll(pageable);
//    }
//
//    @Test
//    @DisplayName("Создаёт аккаунт")
//    void shouldCreateAccount() {
//        // Arrange
//        CreatedAccountRequest request = new CreatedAccountRequest();
//        UserDataDetails user = mock(UserDataDetails.class);
//
//        when(user.getUserId()).thenReturn(id);
//        when(user.getEmail()).thenReturn("test@mail.ru");
//
//        when(accountMapper.toEntity(request)).thenReturn(account);
//        when(accountRepository.existsById(id)).thenReturn(false);
//        when(accountMapper.toDto(account)).thenReturn(dto);
//
//        // Act
//        AccountDto result = accountService.createAccount(request, user);
//
//        // Assert
//        assertThat(result).isEqualTo(dto);
//        assertThat(account.getId()).isEqualTo(id);
//        assertThat(account.getEmail()).isEqualTo("test@mail.ru");
//        verify(accountRepository).save(account);
//    }
//
//    @Test
//    @DisplayName("Бросает исключение, если аккаунт уже существует")
//    void shouldThrowException_whenAccountExists() {
//        // Arrange
//        CreatedAccountRequest request = new CreatedAccountRequest();
//        UserDataDetails user = mock(UserDataDetails.class);
//
//        when(user.getUserId()).thenReturn(id);
//        when(accountRepository.existsById(id)).thenReturn(true);
//
//        // Act + Assert
//        assertThatThrownBy(() -> accountService.createAccount(request, user))
//                .isInstanceOf(AccountException.class)
//                .hasMessage("Аккаунт уже существует!");
//        verify(accountRepository, never()).save(any());
//        verifyNoInteractions(accountMapper);
//    }
//
//    @Test
//    @DisplayName("Ищет аккаунты по фильтру")
//    void shouldSearchAccountsByFilter() {
//        // Arrange
//        AccountByFilterDto filter = new AccountByFilterDto();
//        filter.setPageNumber(0);
//        filter.setPageSize(10);
//
//        Pageable pageable = PageRequest.of(0, 10);
//        Page<Account> page =
//                new PageImpl<>(List.of(account), pageable, 1);
//
//        when(accountRepository.findAll(any(Specification.class), eq(pageable)))
//                .thenReturn(page);
//        when(accountMapper.toDto(account)).thenReturn(dto);
//
//        // Act
//        Page<AccountDto> result = accountService.searchAccountsByFilter(filter);
//
//        // Assert
//        assertThat(result.getContent()).containsExactly(dto);
//    }
//
//    @Test
//    @DisplayName("Возвращает пустой список при пустом списке id")
//    void shouldReturnEmptyList_whenIdsEmpty() {
//        // Act
//        List<AccountDto> result = accountService.getAccountByIds(List.of());
//
//        // Assert
//        assertThat(result).isEmpty();
//        verifyNoInteractions(accountRepository, accountMapper);
//    }
//
//    @Test
//    @DisplayName("Возвращает аккаунты по id")
//    void shouldReturnAccountsByIds() {
//        // Arrange
//        List<UUID> ids = List.of(id);
//
//        when(accountRepository.findAllById(ids)).thenReturn(List.of(account));
//        when(accountMapper.toDtoList(List.of(account))).thenReturn(List.of(dto));
//
//        // Act
//        List<AccountDto> result = accountService.getAccountByIds(ids);
//
//        // Assert
//        assertThat(result).containsExactly(dto);
//    }
//
//    @Test
//    @DisplayName("Возвращает аккаунт по id")
//    void shouldReturnAccount_whenFound() {
//        // Arrange
//        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
//        when(accountMapper.toDto(account)).thenReturn(dto);
//
//        // Act
//        AccountDto result = accountService.getAccountById(id);
//
//        // Assert
//        assertThat(result).isEqualTo(dto);
//        verify(accountRepository).findById(id);
//    }
//
//    @Test
//    @DisplayName("Бросает исключение, если аккаунт не найден")
//    void shouldThrowException_whenAccountNotFound() {
//        // Arrange
//        when(accountRepository.findById(id)).thenReturn(Optional.empty());
//
//        // Act + Assert
//        assertThatThrownBy(() -> accountService.getAccountById(id))
//                .isInstanceOf(AccountException.class)
//                .hasMessage("Аккаунт с таким id не найден!");
//
//        verifyNoInteractions(accountMapper);
//    }
//
////    @Test
////    @DisplayName("Ищет аккаунты по фильтру (AccountSearchDto)")
////    void shouldSearchAccountsBySearchDto() {
////        // Arrange
////        AccountSearchDto request = new AccountSearchDto();
////        Pageable pageable = PageRequest.of(0, 10);
////        Page<Account> page =
////                new PageImpl<>(List.of(account), pageable, 1);
////
////        when(accountRepository.findAll(any(Specification.class), eq(pageable)))
////                .thenReturn(page);
////        when(accountMapper.toDto(account)).thenReturn(dto);
////
////        // Act
////        Page<AccountDto> result =
////                accountService.searchAccountsByFilter(request, pageable);
////
////        // Assert
////        assertThat(result.getContent()).containsExactly(dto);
////    }
//
//    @Test
//    @DisplayName("Возвращает страницу аккаунтов по списку id")
//    void shouldReturnAccountsPageByIds() {
//        // Arrange
//        Pageable pageable = PageRequest.of(0, 10);
//        Page<Account> page =
//                new PageImpl<>(List.of(account), pageable, 1);
//
//        when(accountRepository.findAllByIdIn(List.of(id), pageable))
//                .thenReturn(page);
//        when(accountMapper.toDto(account)).thenReturn(dto);
//
//        // Act
//        Page<AccountDto> result =
//                accountService.getAllAccountByIds(List.of(id), pageable);
//
//        // Assert
//        assertThat(result.getContent()).containsExactly(dto);
//    }
//
////    @Test
////    @DisplayName("Бросает исключение, если event = null")
////    void shouldThrowException_whenEventIsNull() {
////        // Act + Assert
////        assertThatThrownBy(() -> accountService.createAccountAnEvent(null))
////                .isInstanceOf(GeneralException.class)
////                .hasMessage("При регистрации пользователя произошла ошибка!");
////    }
////
////    @Test
////    @DisplayName("Создаёт аккаунт по событию регистрации")
////    void shouldCreateAccount_fromEvent() {
////        // Arrange
////        UserRegisteredEvent event = mock(UserRegisteredEvent.class);
////
////        when(event.getUserId()).thenReturn(id);
////        when(accountRepository.existsById(id)).thenReturn(false);
////        when(accountMapper.toEntity(event)).thenReturn(account);
////
////        // Act
////        accountService.createAccountAnEvent(event);
////
////        // Assert
////        verify(accountRepository).save(account);
////    }
//
//}
