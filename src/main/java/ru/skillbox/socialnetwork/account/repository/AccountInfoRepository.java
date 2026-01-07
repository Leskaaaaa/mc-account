package ru.skillbox.socialnetwork.account.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skillbox.socialnetwork.account.model.AccountInfo;

public interface AccountInfoRepository extends JpaRepository<AccountInfo, Long> {
}
