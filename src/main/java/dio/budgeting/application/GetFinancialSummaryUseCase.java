package dio.budgeting.application;

import dio.budgeting.application.output.CategorySummaryOutput;
import dio.budgeting.application.output.FinancialSummaryOutput;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.stream.Collectors;

@Service
public class GetFinancialSummaryUseCase {
    private final TransactionRepository repository;

    public GetFinancialSummaryUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    @Tool(name = "resumir_gastos_por_periodo",
            description = "Calcula o total de despesas e os totais por categoria em um período")
    public FinancialSummaryOutput execute(
            @ToolParam(description = "Data inicial no formato AAAA-MM-DD") LocalDate startDate,
            @ToolParam(description = "Data final no formato AAAA-MM-DD") LocalDate endDate) {
        ListTransactionsByPeriodUseCase.validatePeriod(startDate, endDate);
        var transactions = repository.findByPeriod(startDate, endDate);
        long totalInCents = transactions.stream().mapToLong(Transaction::amountInCents).sum();

        var categories = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::category))
                .entrySet().stream()
                .map(entry -> new CategorySummaryOutput(
                        entry.getKey().name(),
                        entry.getValue().size(),
                        money(entry.getValue().stream().mapToLong(Transaction::amountInCents).sum())))
                .sorted(Comparator.comparing(CategorySummaryOutput::totalAmount).reversed())
                .toList();

        return new FinancialSummaryOutput(
                startDate, endDate, transactions.size(), money(totalInCents), categories);
    }

    private static BigDecimal money(long cents) {
        return BigDecimal.valueOf(cents, 2);
    }
}
