package soa.client;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import soa.exception.BadRequestException;
import soa.exception.ResourceNotFoundException;

@Component
public class RecordClient {

    private static final Logger logger = LoggerFactory.getLogger(RecordClient.class);
    private static final String SERVICE_URL = "http://servicerecordservice";

    private final WebClient webClient;

    public RecordClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl(SERVICE_URL).build();
    }

    public Map<String, Object> getServiceRecordById(Long recordId, String jwtToken) {
        logger.info("📡 [RecordClient] Calling GET /api/records/{} on servicerecordservice", recordId);
        try {
            WebClient.RequestHeadersSpec<?> spec = webClient.get()
                    .uri("/api/records/{id}", recordId);

            if (jwtToken != null && !jwtToken.isBlank()) {
                spec = spec.header("Authorization", jwtToken.startsWith("Bearer ") ? jwtToken : "Bearer " + jwtToken);
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> response = spec.retrieve()
                    .bodyToMono(Map.class)
                    .block();
            logger.info("✅ [RecordClient] Service record fetched successfully");
            return response;
        } catch (WebClientResponseException.NotFound e) {
            throw new ResourceNotFoundException("Service record not found with id: " + recordId);
        } catch (WebClientResponseException e) {
            logger.error("❌ [RecordClient] Error fetching service record: {}", e.getMessage());
            throw new BadRequestException("Error fetching service record: " + e.getMessage());
        }
    }
}
