package dio.budgeting.application.output;

import dio.budgeting.domain.Transaction;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record TransactionOutput(
        String id,
        String description,
        String category,
        BigDecimal amount,
        LocalDate occurredOn) {

    public static TransactionOutput from(Transaction transaction) {
        return new TransactionOutput(
                transaction.id().value().toString(),
                transaction.description(),
                transaction.category().name(),
                BigDecimal.valueOf(transaction.amountInCents(), 2).setScale(2, RoundingMode.UNNECESSARY),
                transaction.occurredOn());
    }
}

