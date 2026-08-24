package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PersistTransactionUseCaseTest {
    @Test
    void shouldPersistCentsAndReturnAmountInReais() {
        var repository = new InMemoryTransactionRepository();
        var useCase = new PersistTransactionUseCase(repository);

        var result = useCase.execute(new PersistTransactionInput(
                "Mercado", 8050, Category.ALIMENTACAO, LocalDate.of(2026, 8, 10)));

        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("80.50"));
        assertThat(repository.findByCategory(Category.ALIMENTACAO)).hasSize(1);
    }
}

