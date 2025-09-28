package com.example.bankcards.repository.specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.jpa.domain.Specification;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.model.UserFilterModel;

import java.time.LocalDate;
import java.util.List;

public interface UserSpecification {

    static Specification<User> withFilter(UserFilterModel filterModel) {
        return Specification.allOf((
                isEquals("username", filterModel.getUsername()))
                .and(isEquals("firstName", filterModel.getFirstName()))
                .and(isEquals("lastName", filterModel.getLastName()))
                .and(isEquals("email", filterModel.getEmail()))
                .and(isEquals("status", filterModel.getStatus()))
                .and(inCards(filterModel.getCards()))
        );
    }

    private static <T> Specification<User> isEquals(String filedName, T object) {
        return (root, query, criteriaBuilder) -> {
            if (object == null) {
                return null;
            }

            return criteriaBuilder.equal(root.get(filedName), object);
        };
    }

    private static <T> Specification<User> isEquals(LocalDate date) {
        return (root, query, criteriaBuilder) -> {
            if (date == null) {
                return null;
            }

            return criteriaBuilder.equal(
                    criteriaBuilder.function("date", LocalDate.class, root.get("expiryDate")),
                    date
            );
        };
    }

    private static <T> Specification<User> inCards(List<Long> cardId) {
        return (root, query, criteriaBuilder) -> {
            if (CollectionUtils.isEmpty(cardId)) {
                return null;
            }

            Join<User, Card> cardJoin = root.join("cards", JoinType.LEFT);
            Predicate[] predicates = cardId.stream()
                    .map(id -> criteriaBuilder.equal(cardJoin.get("id"), id))
                    .toArray(Predicate[]::new);

            return criteriaBuilder.or(predicates);
        };
    }
}
