package soa.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GatewayService {

    private static final Logger logger = LoggerFactory.getLogger(GatewayService.class);
    private final LoadBalancerClient loadBalancerClient;

    public GatewayService(LoadBalancerClient loadBalancerClient) {
        this.loadBalancerClient = loadBalancerClient;
    }

    public ResponseEntity<String> invokeService(HttpMethod method,
                                               String service,
                                               String endpoint,
                                               Object data,
                                               String token) {

        // Resolve target instance via Eureka-registered LoadBalancerClient for round-robin balancing
        ServiceInstance instance = loadBalancerClient.choose(service);

        if (instance == null) {
            logger.error("No service instances found for {}", service);
            return ResponseEntity.status(503)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(String.format("{\"message\": \"Service '%s' unavailable\", \"status\": 503}", service));
        }

        String targetUrl = String.format("%s/%s", instance.getUri(), endpoint);

        logger.info("Gateway forwarding {} request to target instance [{}]: {}", method, instance.getInstanceId(), targetUrl);

        RestClient client = RestClient.create();

        try {
            RestClient.RequestBodySpec requestSpec = client.method(method)
                    .uri(targetUrl)
                    .headers(headers -> {
                        if (token != null && !token.isBlank()) {
                            headers.set(HttpHeaders.AUTHORIZATION, token.startsWith("Bearer ") ? token : "Bearer " + token);
                        }
                    });

            if (data != null && (method == HttpMethod.POST || method == HttpMethod.PUT || method == HttpMethod.PATCH)) {
                requestSpec.contentType(MediaType.APPLICATION_JSON).body(data);
            }

            return requestSpec.retrieve()
                    .toEntity(String.class);

        } catch (org.springframework.web.client.HttpClientErrorException | org.springframework.web.client.HttpServerErrorException ex) {
            logger.error("Error from downstream service {}: {} - {}", service, ex.getStatusCode(), ex.getResponseBodyAsString());
            return ResponseEntity.status(ex.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ex.getResponseBodyAsString());
        } catch (Exception ex) {
            logger.error("Gateway error invoking service {}: {}", service, ex.getMessage(), ex);
            return ResponseEntity.status(500)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(String.format("{\"message\": \"Gateway error: %s\", \"status\": 500}", ex.getMessage()));
        }
    }
}