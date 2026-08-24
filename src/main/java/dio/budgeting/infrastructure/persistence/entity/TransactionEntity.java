package dio.budgeting.infrastructure.persistence.entity;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class TransactionEntity {
    @Id
    private UUID id;
    private String description;
    private long amountInCents;
    @Enumerated(EnumType.STRING)
    private Category category;
    private LocalDate occurredOn;

    protected TransactionEntity() {
    }

    private TransactionEntity(UUID id, String description, long amountInCents,
                              Category category, LocalDate occurredOn) {
        this.id = id;
        this.description = description;
        this.amountInCents = amountInCents;
        this.category = category;
        this.occurredOn = occurredOn;
    }

    public static TransactionEntity from(Transaction transaction) {
        return new TransactionEntity(transaction.id().value(), transaction.description(),
                transaction.amountInCents(), transaction.category(), transaction.occurredOn());
    }

    public Transaction toDomain() {
        return new Transaction(new TransactionId(id), description, amountInCents, category, occurredOn);
    }
}

