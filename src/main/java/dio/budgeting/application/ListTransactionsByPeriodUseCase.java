package dio.budgeting.application;

import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ListTransactionsByPeriodUseCase {
    private final TransactionRepository repository;

    public ListTransactionsByPeriodUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    @Tool(name = "listar_transacoes_por_periodo",
            description = "Lista as despesas realizadas entre duas datas, incluindo as datas inicial e final")
    public List<TransactionOutput> execute(
            @ToolParam(description = "Data inicial no formato AAAA-MM-DD") LocalDate startDate,
            @ToolParam(description = "Data final no formato AAAA-MM-DD") LocalDate endDate) {
        validatePeriod(startDate, endDate);
        return repository.findByPeriod(startDate, endDate).stream().map(TransactionOutput::from).toList();
    }

    static void validatePeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("As datas inicial e final são obrigatórias");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final");
        }
    }
}

