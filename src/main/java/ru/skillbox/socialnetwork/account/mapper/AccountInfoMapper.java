package ru.skillbox.socialnetwork.account.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import ru.skillbox.socialnetwork.account.dto.request.CreatedAccountRequest;
import ru.skillbox.socialnetwork.account.model.AccountInfo;

@Mapper(componentModel = "spring")
public interface AccountInfoMapper {

    void updateEntity(
            @MappingTarget AccountInfo accountInfo,
            CreatedAccountRequest dto
    );

}
