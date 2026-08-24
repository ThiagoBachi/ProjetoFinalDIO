package dio.budgeting.application.input;

import dio.budgeting.domain.Category;
import org.springframework.ai.tool.annotation.ToolParam;

import java.time.LocalDate;

public record PersistTransactionInput(
        @ToolParam(description = "Descrição do gasto") String description,
        @ToolParam(description = "Valor exato do gasto em centavos") long amountInCents,
        @ToolParam(description = "Categoria do gasto") Category category,
        @ToolParam(description = "Data do gasto no formato AAAA-MM-DD", required = false) LocalDate occurredOn) {
}

