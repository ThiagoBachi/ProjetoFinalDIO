package dio.budgeting.domain;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository {
    Transaction save(Transaction transaction);

    List<Transaction> findByCategory(Category category);

    List<Transaction> findByPeriod(LocalDate startDate, LocalDate endDate);
}

