package ru.skillbox.socialnetwork.account.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.skillbox.socialnetwork.account.client.auth.UserDataDetails;
import ru.skillbox.socialnetwork.account.dto.request.AccountByFilterDto;
import ru.skillbox.socialnetwork.account.dto.request.AccountSearchDto;
import ru.skillbox.socialnetwork.account.dto.request.CreatedAccountRequest;
import ru.skillbox.socialnetwork.account.dto.response.AccountDto;
import ru.skillbox.socialnetwork.account.exception.ErrorMessageResponse;
import ru.skillbox.socialnetwork.account.service.AccountService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    /**
     *  GET /api/v1/account/me - Получить текущий аккаунт
     */
    @Operation(summary = "Получить текущий аккаунт")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Аккаунт найден",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AccountDto.class))),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @GetMapping("/me")
    public ResponseEntity<AccountDto> getCurrentAccount(@AuthenticationPrincipal UserDataDetails user) {
        AccountDto accountDto = accountService.getAccountById(user.getUserId());
        return ResponseEntity.ok(accountDto);
    }

    /**
     *  PUT /api/v1/account/me - Обновить текущий аккаунт
     */
    @Operation(summary = "Обновить текущий аккаунт")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Аккаунт обновлён",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AccountDto.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @PutMapping("/me")
    public ResponseEntity<AccountDto> editCurrentAccount(
            @RequestBody CreatedAccountRequest dto,
            @AuthenticationPrincipal UserDataDetails user
    ) {
        return ResponseEntity.ok(accountService.updateAccount(dto, user));
    }

    /**
     *  DELETE /api/v1/account/me - Удалить текущий аккаунт
     */
    @Operation(summary = "Удалить текущий аккаунт")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Аккаунт удалён",
                    content = @Content(mediaType = "text/plain",
                            schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @DeleteMapping("/me")
    public ResponseEntity<String> deleteCurrentAccount(@AuthenticationPrincipal UserDataDetails user) {
        return ResponseEntity.ok(accountService.deleteAccountById(user.getUserId()));
    }

    /**
     *  PUT /api/v1/account/block/{id} - Заблокировать аккаунт
     */
    @Operation(summary = "Заблокировать аккаунт")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Аккаунт заблокирован"),
            @ApiResponse(responseCode = "404", description = "Аккаунт не найден",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @PutMapping("/block/{id}")
    public ResponseEntity<?> blockAccountById(@PathVariable UUID id) {
        accountService.blockedAccountById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     *  DELETE /api/v1/account/block/{id} - Разблокировать аккаунт
     */
    @Operation(summary = "Разблокировать аккаунт")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Аккаунт разблокирован"),
            @ApiResponse(responseCode = "404", description = "Аккаунт не найден",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @DeleteMapping("/block/{id}")
    public ResponseEntity<?> unblockAccountById(@PathVariable UUID id) {
        accountService.unblockedAccountById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     *  GET /api/v1/account - Получить все аккаунты (постранично)
     */
    @Operation(summary = "Получить все аккаунты (постранично)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Страница аккаунтов",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @GetMapping
    public ResponseEntity<?> getAllAccounts(
            @PageableDefault(sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        Page<AccountDto> accountDTO = accountService.getAllAccounts(pageable);
        return ResponseEntity.ok(accountDTO);
    }

    /**
     *  POST /api/v1/account - Создать аккаунт
     */
    @Operation(summary = "Создать аккаунт")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Аккаунт создан",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AccountDto.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @PostMapping
    public ResponseEntity<?> createAccount(
            @AuthenticationPrincipal UserDataDetails user,
            @RequestBody CreatedAccountRequest dto
    ) {
        AccountDto accountDTO = accountService.createAccount(dto, user);
        return ResponseEntity.ok(accountDTO);
    }

    /**
     *  POST /api/v1/account/searchByFilter - Поиск аккаунтов по расширенному фильтру
     */
    @Operation(summary = "Поиск аккаунтов по расширенному фильтру")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Результаты поиска",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "400", description = "Некорректный фильтр",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @PostMapping("/searchByFilter")
    public ResponseEntity<Page<AccountDto>> searchAccountsByFilter(@RequestBody AccountByFilterDto filterDTO) {
        return ResponseEntity.ok(accountService.searchAccountsByFilter(filterDTO));
    }

    /**
     *  POST /api/v1/account/find - Найти аккаунты по списку UUID
     */
    @Operation(summary = "Найти аккаунты по списку UUID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Аккаунты найдены",
                    content = @Content(mediaType = "application/json",
                            array = @io.swagger.v3.oas.annotations.media.ArraySchema(
                                    schema = @Schema(implementation = AccountDto.class)))),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @PostMapping("/find")
    public ResponseEntity<List<AccountDto>> findAccountsByIds(@RequestBody List<UUID> ids) {
        return ResponseEntity.ok(accountService.getAccountByIds(ids));
    }

    /**
     *  GET /api/v1/account/{id} - Получить аккаунт по UUID
     */
    @Operation(summary = "Получить аккаунт по UUID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Аккаунт найден",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AccountDto.class))),
            @ApiResponse(responseCode = "404", description = "Аккаунт не найден",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getAccountById(@PathVariable UUID id) {
        AccountDto findingAccount = accountService.getAccountById(id);
        return ResponseEntity.ok(findingAccount);
    }

    /**
     *  GET /api/v1/account/search - Поиск аккаунтов (с пагинацией)
     */
    @Operation(summary = "Поиск аккаунтов (с пагинацией)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Результаты поиска",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры поиска",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @GetMapping("/search")
    public ResponseEntity<Page<AccountDto>> searchAccounts(
            AccountSearchDto request,
            @PageableDefault(sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(accountService.searchAccountsByFilter(request, pageable));
    }

    /**
     *  GET /api/v1/account/accountIds - Получить аккаунты по списку UUID (постранично)
     */
    @Operation(summary = "Получить аккаунты по списку UUID (постранично)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Страница аккаунтов",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorMessageResponse.class)))
    })
    @GetMapping("/accountIds")
    public ResponseEntity<Page<AccountDto>> getAccountsByIds(
            @RequestParam("ids") List<UUID> ids,
            @PageableDefault(sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(accountService.getAllAccountByIds(ids, pageable));
    }

}
