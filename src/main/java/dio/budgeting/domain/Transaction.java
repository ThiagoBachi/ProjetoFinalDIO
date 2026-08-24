package dio.budgeting.domain;

import java.time.LocalDate;
import java.util.Objects;

public record Transaction(
        TransactionId id,
        String description,
        long amountInCents,
        Category category,
        LocalDate occurredOn) {

    public Transaction {
        Objects.requireNonNull(id, "O identificador é obrigatório");
        Objects.requireNonNull(category, "A categoria é obrigatória");
        Objects.requireNonNull(occurredOn, "A data é obrigatória");
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("A descrição é obrigatória");
        }
        if (amountInCents <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero");
        }
        description = description.trim();
    }

    public static Transaction create(String description, long amountInCents,
                                     Category category, LocalDate occurredOn) {
        return new Transaction(TransactionId.newId(), description, amountInCents, category, occurredOn);
    }
}

