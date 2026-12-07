package net.enset.exam.chatbotservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class McpToolsService {

    private final WebClient webClient;

    public McpToolsService(WebClient.Builder webClientBuilder,
                           @Value("${gateway.base-url:http://gateway-service:8888}") String gatewayBaseUrl) {
        this.webClient = webClientBuilder.baseUrl(gatewayBaseUrl).build();
    }

    public String getBeneficiaries() {
        return webClient.get()
                .uri("/beneficiary-service/queries/beneficiaries")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    public String getTransfers() {
        return webClient.get()
                .uri("/transfer-service/queries/transfers")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}
