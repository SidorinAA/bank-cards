package com.example.bankcards.repository.specification;

import org.springframework.data.jpa.domain.Specification;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.model.CardFilterModel;

import java.time.LocalDate;

public interface CardSpecification {

    static Specification<Card> withFilter(CardFilterModel filterModel) {
        return Specification.allOf((
                isEquals("cardHolder", filterModel.getCardHolder()))
                        .and(isEquals("status", filterModel.getStatus()))
                        .and(isEquals("cardNumber", filterModel.getCardNumber()))
                        .and(isEquals("balance", filterModel.getBalance()))
                        .and(isEquals(filterModel.getExpiryDate()))
                        .and(isEquals("user", filterModel.getUser()))
        );
    }

    private static <T> Specification<Card> isEquals(String filedName, T object) {
        return (root, query, criteriaBuilder) -> {
            if (object == null) {
                return null;
            }

            return criteriaBuilder.equal(root.get(filedName), object);
        };
    }

    private static <T> Specification<Card> isEquals(LocalDate date) {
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
}
