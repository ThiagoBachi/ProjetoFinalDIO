package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class PersistTransactionUseCase {
    private final TransactionRepository repository;

    public PersistTransactionUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    @Tool(name = "registrar_transacao", description = "Registra uma nova despesa financeira")
    public TransactionOutput execute(PersistTransactionInput input) {
        LocalDate date = input.occurredOn() == null ? LocalDate.now() : input.occurredOn();
        var transaction = Transaction.create(
                input.description(), input.amountInCents(), input.category(), date);
        return TransactionOutput.from(repository.save(transaction));
    }
}

