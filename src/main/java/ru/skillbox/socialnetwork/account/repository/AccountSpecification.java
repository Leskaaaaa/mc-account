package ru.skillbox.socialnetwork.account.repository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ru.skillbox.socialnetwork.account.dto.request.AccountSearchDto;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.model.AccountInfo;

import java.util.ArrayList;
import java.util.List;

public class AccountSpecification {
    public static Specification<Account> byRequest(AccountSearchDto req) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            Join<Account, AccountInfo> info = root.join("accountInfo");

            if (req.getIds() != null && !req.getIds().isEmpty())
                predicates.add(root.get("id").in(req.getIds()));

            if (req.getFirstName() != null && !req.getFirstName().isBlank())
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(info.get("firstName")),
                        "%" + req.getFirstName().toLowerCase() + "%"));

            if (req.getLastName() != null && !req.getLastName().isBlank())
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(info.get("lastName")),
                        "%" + req.getLastName().toLowerCase() + "%"));

            if (req.getCity() != null)
                predicates.add(criteriaBuilder.equal(root.get("city"), req.getCity()));

            if (req.getCountry() != null)
                predicates.add(criteriaBuilder.equal(root.get("country"),req.getCountry()));

            if (req.getIsBlocked() != null)
                predicates.add(criteriaBuilder.equal(root.get("isBlocked"),req.getIsBlocked()));

            if (req.getIsDeleted() != null)
                predicates.add(criteriaBuilder.equal(root.get("isDeleted"),req.getIsDeleted()));

            if (req.getAgeTo() != null)
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("ageTo"),req.getAgeTo()));

            if (req.getAgeFrom() != null)
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("ageFrom"),req.getAgeFrom()));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
