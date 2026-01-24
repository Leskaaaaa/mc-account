package ru.skillbox.socialnetwork.account.mapper;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.skillbox.socialnetwork.account.client.auth.UserDataDetails;
import ru.skillbox.socialnetwork.account.dto.kafka.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.dto.request.CreatedAccountRequest;
import ru.skillbox.socialnetwork.account.dto.response.AccountDto;
import ru.skillbox.socialnetwork.account.dto.telegram.response.AccountTelegramResponse;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.model.AccountInfo;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(target = "id", source = "user.userId")
    @Mapping(target = "accountInfo.phone", source = "dto.phone")
    @Mapping(target = "accountInfo.firstName", source = "dto.firstName")
    @Mapping(target = "accountInfo.lastName", source = "dto.lastName")
    @Mapping(target = "accountInfo.photo", source = "dto.photo")
    @Mapping(target = "accountInfo.about", source = "dto.about")
    @Mapping(target = "accountInfo.city", source = "dto.city")
    @Mapping(target = "accountInfo.country", source = "dto.country")
    @Mapping(target = "accountInfo.birthDate", source = "dto.birthDate")
    @Mapping(target = "accountInfo.photoName", source = "dto.photoName")
    @Mapping(target = "accountInfo.emojiStatus", source = "dto.emojiStatus")
    Account toEntity(CreatedAccountRequest dto, UserDataDetails user);


    @Mapping(target = "phone", source = "accountInfo.phone")
    @Mapping(target = "photo", source = "accountInfo.photo")
    @Mapping(target = "about", source = "accountInfo.about")
    @Mapping(target = "city", source = "accountInfo.city")
    @Mapping(target = "country", source = "accountInfo.country")
    @Mapping(target = "birthDate", source = "accountInfo.birthDate")
    @Mapping(target = "photoName", source = "accountInfo.photoName")
    @Mapping(target = "emojiStatus", source = "accountInfo.emojiStatus")
    @Mapping(target = "firstName", source = "accountInfo.firstName")
    @Mapping(target = "lastName", source = "accountInfo.lastName")
    AccountDto toDto(Account account);


    List<AccountDto> toDtoList(List<Account> accounts);


    @Mapping(target = "id", source = "userId")
    @Mapping(target = "createdOn", source = "registeredAt")
    @Mapping(target = "updatedOn", source = "registeredAt")
    @Mapping(target = "lastOnlineTime", source = "registeredAt")
    Account toEntity(UserRegisteredEvent event);

    @AfterMapping
    default void linkAccountInfo(UserRegisteredEvent event,
                                 @MappingTarget Account account) {
        if (account.getAccountInfo() != null) {
            return;
        }

        AccountInfo info = new AccountInfo();

        info.setFirstName(event.getFirstName());
        info.setLastName(event.getLastName());
        info.setAccount(account);

        account.setAccountInfo(info);
    }


    AccountTelegramResponse toTelegramDtoList(Account account);
    
    List<AccountTelegramResponse> toTelegramDtoList(List<Account> accounts);

}
