package com.example.supportticketapi.specification;

import com.example.supportticketapi.entity.AppUser;
import com.example.supportticketapi.enums.UserRole;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class UserSpecifications {

    private UserSpecifications() {
    }

    public static Specification<AppUser> roleEquals(UserRole role) {
        return (root, query, criteriaBuilder) ->
                role == null ? criteriaBuilder.conjunction() : criteriaBuilder.equal(root.get("role"), role);
    }

    public static Specification<AppUser> activeEquals(Boolean active) {
        return (root, query, criteriaBuilder) ->
                active == null ? criteriaBuilder.conjunction() : criteriaBuilder.equal(root.get("active"), active);
    }

    public static Specification<AppUser> search(String search) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(search)) {
                return criteriaBuilder.conjunction();
            }

            String normalized = "%" + search.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), normalized),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), normalized)
            );
        };
    }
}
