package dio.budgeting.application.output;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FinancialSummaryOutput(
        LocalDate startDate,
        LocalDate endDate,
        long transactionCount,
        BigDecimal totalAmount,
        List<CategorySummaryOutput> categories) {
}
