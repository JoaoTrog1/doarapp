package doar.app.user.domain;


import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class UserSpecification {

    public static Specification<User> searchByTerm(String term) {
        if (!StringUtils.hasText(term)) {
            return (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        }

        String searchTerm = "%" + term.toLowerCase() + "%";

        return (root, query, criteriaBuilder) -> {
            Predicate emailMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), searchTerm);

            Predicate usernameMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("username")), searchTerm);

            return criteriaBuilder.or(emailMatch, usernameMatch);
        };
    }

}
