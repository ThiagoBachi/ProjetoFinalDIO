package dio.budgeting.infrastructure.http.request;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record TransactionRequest(
        @NotBlank String description,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotNull Category category,
        LocalDate occurredOn) {

    public PersistTransactionInput toInput() {
        long cents = amount.setScale(2, RoundingMode.UNNECESSARY)
                .movePointRight(2).longValueExact();
        return new PersistTransactionInput(description, cents, category, occurredOn);
    }
}

