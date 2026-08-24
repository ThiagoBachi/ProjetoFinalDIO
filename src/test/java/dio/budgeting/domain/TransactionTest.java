package dio.budgeting.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionTest {
    @Test
    void shouldRejectZeroOrNegativeAmount() {
        assertThatThrownBy(() -> Transaction.create(
                "Mercado", 0, Category.ALIMENTACAO, LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maior que zero");
    }
}

