package dio.budgeting.infrastructure.http;

import dio.budgeting.application.GetFinancialSummaryUseCase;
import dio.budgeting.application.ListTransactionsByCategoryUseCase;
import dio.budgeting.application.ListTransactionsByPeriodUseCase;
import dio.budgeting.application.PersistTransactionUseCase;
import dio.budgeting.application.ProcessVoiceCommandUseCase;
import dio.budgeting.application.output.FinancialSummaryOutput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.infrastructure.http.request.TransactionRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/transactions")
public class TransactionController {
    private final PersistTransactionUseCase persist;
    private final ListTransactionsByCategoryUseCase listByCategory;
    private final ListTransactionsByPeriodUseCase listByPeriod;
    private final GetFinancialSummaryUseCase summary;
    private final ProcessVoiceCommandUseCase voiceCommand;

    public TransactionController(PersistTransactionUseCase persist,
                                 ListTransactionsByCategoryUseCase listByCategory,
                                 ListTransactionsByPeriodUseCase listByPeriod,
                                 GetFinancialSummaryUseCase summary,
                                 ProcessVoiceCommandUseCase voiceCommand) {
        this.persist = persist;
        this.listByCategory = listByCategory;
        this.listByPeriod = listByPeriod;
        this.summary = summary;
        this.voiceCommand = voiceCommand;
    }

    @PostMapping
    public ResponseEntity<TransactionOutput> create(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.status(201).body(persist.execute(request.toInput()));
    }

    @GetMapping("/category/{category}")
    public List<TransactionOutput> listByCategory(@PathVariable Category category) {
        return listByCategory.execute(category);
    }

    @GetMapping
    public List<TransactionOutput> listByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return listByPeriod.execute(startDate, endDate);
    }

    @GetMapping("/summary")
    public FinancialSummaryOutput summary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return summary.execute(startDate, endDate);
    }

    @PostMapping(value = "/ai/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mpeg")
    public ResponseEntity<Resource> processVoice(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) throw new IllegalArgumentException("O arquivo de áudio está vazio");
        var resource = new ByteArrayResource(voiceCommand.execute(file.getResource()));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("resposta.mp3").build().toString())
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(resource);
    }

    @PostMapping(value = "/ai/text", consumes = MediaType.TEXT_PLAIN_VALUE)
    public Map<String, String> processText(@RequestBody @NotBlank String command) {
        return Map.of("answer", voiceCommand.executeText(command));
    }
}

