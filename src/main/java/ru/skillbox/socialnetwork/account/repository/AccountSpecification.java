package ru.skillbox.socialnetwork.account.repository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ru.skillbox.socialnetwork.account.dto.request.AccountSearchDto;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.model.AccountInfo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AccountSpecification {
    public static Specification<Account> byRequest(AccountSearchDto req) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            Join<Account, AccountInfo> info = root.join("accountInfo");

            if (req.ids() != null && !req.ids().isEmpty())
                predicates.add(root.get("id").in(req.ids()));

            if (req.firstName() != null && !req.firstName().isBlank())
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(info.get("firstName")),
                        "%" + req.firstName().toLowerCase() + "%"));

            if (req.lastName() != null && !req.lastName().isBlank())
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(info.get("lastName")),
                        "%" + req.lastName().toLowerCase() + "%"));

            if (req.city() != null)
                predicates.add(criteriaBuilder.equal(root.get("city"), req.city()));

            if (req.country() != null)
                predicates.add(criteriaBuilder.equal(root.get("country"),req.country()));

            if (req.isBlocked() != null)
                predicates.add(criteriaBuilder.equal(root.get("isBlocked"),req.isBlocked()));

            if (req.isDeleted() != null)
                predicates.add(criteriaBuilder.equal(root.get("isDeleted"),req.isDeleted()));

            if (req.ageTo() != null) {
                // from - возраст искомого пользователя "от"
                var from = LocalDate.now().minusYears(req.ageTo());
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        info.get("birthDate"),
                        from
                        )
                );
            }

            if (req.ageFrom() != null) {
                // to - возраст искомого пользователя "до"
                var to = LocalDate.now().minusYears(req.ageFrom());
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        info.get("birthDate"),
                        to
                        )
                );
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
