package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

class InMemoryTransactionRepository implements TransactionRepository {
    private final List<Transaction> transactions = new ArrayList<>();

    @Override
    public Transaction save(Transaction transaction) {
        transactions.add(transaction);
        return transaction;
    }

    @Override
    public List<Transaction> findByCategory(Category category) {
        return transactions.stream().filter(item -> item.category() == category).toList();
    }

    @Override
    public List<Transaction> findByPeriod(LocalDate startDate, LocalDate endDate) {
        return transactions.stream()
                .filter(item -> !item.occurredOn().isBefore(startDate))
                .filter(item -> !item.occurredOn().isAfter(endDate))
                .toList();
    }
}

