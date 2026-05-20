package com.floratrack.service;
 
import com.theokanning.openai.service.OpenAiService;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
 
import java.util.ArrayList;
import java.util.List;
import java.time.Duration;
 
@Service
public class AIPlantAssistantService {
 
    private static final Logger log = LoggerFactory.getLogger(AIPlantAssistantService.class);
 
    @Value("${openai.api.key:}")
    private String openaiApiKey;
 
    private OpenAiService openAiService;
 
    public AIPlantAssistantService() {
    }
 
    private OpenAiService getOpenAiService() {
        if (openAiService == null && openaiApiKey != null && !openaiApiKey.trim().isEmpty()) {
            openAiService = new OpenAiService(openaiApiKey, Duration.ofSeconds(30));
        }
        return openAiService;
    }
 
    public String askQuestion(String question) {
        try {
            if (getOpenAiService() != null) {
                return askOpenAI(question);
            }
        } catch (Exception e) {
            log.error("Error al conectar con OpenAI", e);
        }
 
        return getLocalAnswer(question);
    }
 
    private String askOpenAI(String question) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage(ChatMessageRole.SYSTEM.value(),
                "Eres un experto botánico especializado en plantas de interior. Responde de forma breve, precisa y útil."));
        messages.add(new ChatMessage(ChatMessageRole.USER.value(), question));
 
        ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model("gpt-4o-mini")
                .messages(messages)
                .maxTokens(300)
                .temperature(0.7)
                .build();
 
        var response = getOpenAiService().createChatCompletion(request);
        return response.getChoices().get(0).getMessage().getContent();
    }
 
    private String getLocalAnswer(String question) {
        String lowerQuestion = question.toLowerCase();
 
        if (contains(lowerQuestion, "riego", "agua")) {
            return "El riego es crucial para el cuidado de las plantas. La mayoría de plantas de interior " +
                    "necesitan agua cuando el sustrato está seco en la superficie. Evita el encharcamiento y " +
                    "adapta la frecuencia según la estación. En invierno, riega menos frecuentemente. " +
                    "Usa agua a temperatura ambiente.";
        }
 
        if (contains(lowerQuestion, "luz", "luminosidad", "sombra")) {
            return "La luz es esencial para la fotosíntesis. La mayoría de plantas de interior prefieren " +
                    "luz indirecta o semisombra. Evita la luz directa del sol, que puede quemar las hojas. " +
                    "Coloca las plantas cerca de una ventana con luz filtrada. Si la planta crece hacia un lado, " +
                    "rótala regularmente para un crecimiento uniforme.";
        }
 
        if (contains(lowerQuestion, "humedad")) {
            return "La humedad es importante para muchas plantas tropicales. Puedes aumentarla rociando las hojas " +
                    "con agua destilada, usando un humidificador o colocando la maceta sobre una bandeja con piedras húmedas. " +
                    "Evita mojar las flores directamente. Mantén la humedad entre el 50-80% para la mayoría de plantas.";
        }
 
        if (contains(lowerQuestion, "enfermedad", "hojas marrones", "amarillas", "plagas", "insectos")) {
            return "Las plagas comunes incluyen ácaros, cochinillas y pulgones. Si ves signos de plagas, " +
                    "aísla la planta y trata con insecticida natural. Las hojas amarillas suelen indicar exceso de agua. " +
                    "Las hojas marrones indican baja humedad o quemaduras por el sol. Mejora la ventilación y revisa regularmente.";
        }
 
        if (contains(lowerQuestion, "fertilizante", "nutriente", "abono")) {
            return "Fertiliza durante la época de crecimiento (primavera y verano) cada 2-4 semanas. " +
                    "Usa un fertilizante equilibrado disuelto en agua. En otoño e invierno, reduce la frecuencia. " +
                    "No sobre-fertilices, ya que puede quemar las raíces. Sigue las instrucciones del producto.";
        }
 
        if (contains(lowerQuestion, "trasplante", "maceta", "sustrato")) {
            return "Trasplanta cuando la planta supera la maceta (raíces salen del drenaje). Usa un sustrato de calidad " +
                    "con buen drenaje. La mejor época es primavera. Aumenta el tamaño de la maceta en 2-5 cm. " +
                    "No trasplantes inmediatamente después de comprarla; espera 2-3 semanas.";
        }
 
        if (contains(lowerQuestion, "toxicidad", "venenosa", "tóxica")) {
            return "Algunas plantas son tóxicas para mascotas o niños. Antes de traer una planta a casa, " +
                    "verifica su nivel de toxicidad. Coloca plantas tóxicas fuera del alcance. Si hay mascotas, " +
                    "considera plantas seguras como el Chlorophytum o la Areca.";
        }
 
        if (contains(lowerQuestion, "temperatura")) {
            return "La mayoría de plantas de interior prefieren temperaturas entre 15-25°C. Evita cambios bruscos " +
                    "de temperatura y corrientes de aire. Mantén las plantas alejadas de radiadores, aire acondicionado " +
                    "y puertas que abren al exterior. La temperatura nocturna puede ser ligeramente más baja.";
        }
 
        return "Soy un experto botánico especializado en plantas de interior. Puedo ayudarte con preguntas sobre " +
                "riego, luz, humedad, plagas, enfermedades, fertilizantes, trasplantes, toxicidad y cuidados generales. " +
                "¿Cuál es tu pregunta específica?";
    }
 
    private boolean contains(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}