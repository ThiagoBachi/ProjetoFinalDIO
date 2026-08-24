package dio.budgeting.application;

import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class ProcessVoiceCommandUseCase {
    private final TranscriptionModel transcriptionModel;
    private final ChatClient chatClient;
    private final TextToSpeechModel textToSpeechModel;

    public ProcessVoiceCommandUseCase(
            TranscriptionModel transcriptionModel,
            ChatClient.Builder chatClientBuilder,
            TextToSpeechModel textToSpeechModel,
            PersistTransactionUseCase persistTransaction,
            ListTransactionsByCategoryUseCase listByCategory,
            ListTransactionsByPeriodUseCase listByPeriod,
            GetFinancialSummaryUseCase financialSummary,
            @Value("classpath:prompts/system-message.st") Resource systemPrompt) throws IOException {
        this.transcriptionModel = transcriptionModel;
        this.textToSpeechModel = textToSpeechModel;
        this.chatClient = chatClientBuilder
                .defaultSystem(systemPrompt.getContentAsString(StandardCharsets.UTF_8))
                .defaultTools(persistTransaction, listByCategory, listByPeriod, financialSummary)
                .build();
    }

    public byte[] execute(Resource audioFile) {
        String transcription = transcriptionModel.transcribe(audioFile);
        String answer = chatClient.prompt().user(transcription).call().content();
        if (answer == null || answer.isBlank()) {
            answer = "Não consegui gerar uma resposta. Por favor, tente novamente.";
        }
        return textToSpeechModel.call(answer);
    }

    public String executeText(String command) {
        return chatClient.prompt().user(command).call().content();
    }
}
