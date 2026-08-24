package dio.budgeting.domain;

import java.util.UUID;

public record TransactionId(UUID value) {
    public TransactionId {
        if (value == null) throw new IllegalArgumentException("O identificador é obrigatório");
    }

    public static TransactionId newId() {
        return new TransactionId(UUID.randomUUID());
    }
}

