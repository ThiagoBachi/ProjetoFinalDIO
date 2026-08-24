package dio.budgeting.application;

import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListTransactionsByCategoryUseCase {
    private final TransactionRepository repository;

    public ListTransactionsByCategoryUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    @Tool(name = "listar_transacoes_por_categoria",
            description = "Lista todas as despesas de uma categoria")
    public List<TransactionOutput> execute(
            @ToolParam(description = "Categoria que será consultada") Category category) {
        return repository.findByCategory(category).stream().map(TransactionOutput::from).toList();
    }
}

