package dio.budgeting.infrastructure.persistence.repository;

import dio.budgeting.domain.Category;
import dio.budgeting.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TransactionEntityRepository extends JpaRepository<TransactionEntity, UUID> {
    List<TransactionEntity> findAllByCategoryOrderByOccurredOnDesc(Category category);

    List<TransactionEntity> findAllByOccurredOnBetweenOrderByOccurredOnDesc(
            LocalDate startDate, LocalDate endDate);
}

