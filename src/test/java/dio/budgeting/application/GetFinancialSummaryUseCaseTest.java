package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GetFinancialSummaryUseCaseTest {
    private final InMemoryTransactionRepository repository = new InMemoryTransactionRepository();
    private final GetFinancialSummaryUseCase useCase = new GetFinancialSummaryUseCase(repository);

    @Test
    void shouldCalculateTotalAndGroupExpensesByCategory() {
        repository.save(Transaction.create("Mercado", 8050, Category.ALIMENTACAO,
                LocalDate.of(2026, 8, 10)));
        repository.save(Transaction.create("Restaurante", 4990, Category.ALIMENTACAO,
                LocalDate.of(2026, 8, 12)));
        repository.save(Transaction.create("Ônibus", 500, Category.TRANSPORTE,
                LocalDate.of(2026, 8, 13)));
        repository.save(Transaction.create("Fora do período", 9999, Category.OUTROS,
                LocalDate.of(2026, 7, 1)));

        var result = useCase.execute(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31));

        assertThat(result.transactionCount()).isEqualTo(3);
        assertThat(result.totalAmount()).isEqualByComparingTo(new BigDecimal("135.40"));
        assertThat(result.categories()).hasSize(2);
        assertThat(result.categories().getFirst().category()).isEqualTo("ALIMENTACAO");
        assertThat(result.categories().getFirst().totalAmount())
                .isEqualByComparingTo(new BigDecimal("130.40"));
    }

    @Test
    void shouldRejectInvalidPeriod() {
        assertThatThrownBy(() -> useCase.execute(
                LocalDate.of(2026, 8, 31), LocalDate.of(2026, 8, 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("data inicial");
    }
}

