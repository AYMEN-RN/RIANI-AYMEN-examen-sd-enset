package net.enset.exam.chatbotservice.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import net.enset.exam.chatbotservice.dto.ChatRequest;
import net.enset.exam.chatbotservice.dto.ChatResponse;
import net.enset.exam.chatbotservice.service.McpToolsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final McpToolsService mcpToolsService;
    private final ObjectMapper objectMapper;

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String query = request.query() == null ? "" : request.query().toLowerCase(Locale.ROOT);

        if (query.contains("bénéficiaire") || query.contains("beneficiaire")) {
            return new ChatResponse(formatBeneficiaries(mcpToolsService.getBeneficiaries()), "beneficiaries");
        }
        if (query.contains("virement") || query.contains("transfert") || query.contains("transfer")) {
            return new ChatResponse(formatTransfers(mcpToolsService.getTransfers()), "transfers");
        }
        return new ChatResponse(
                "Je peux vous renseigner sur vos bénéficiaires ou vos virements. "
                        + "Essayez : « Liste mes bénéficiaires » ou « Affiche mes virements ».",
                "none");
    }

    private String formatBeneficiaries(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            if (!root.isArray() || root.isEmpty()) {
                return "Vous n'avez aucun bénéficiaire enregistré.";
            }
            StringBuilder sb = new StringBuilder("Vous avez ")
                    .append(root.size()).append(" bénéficiaire(s) :\n");
            int i = 1;
            for (JsonNode node : root) {
                sb.append(i++).append(". ")
                        .append(text(node, "nom")).append(" ")
                        .append(text(node, "prenom"))
                        .append(" (").append(text(node, "typePersonne")).append(")")
                        .append(" - RIB : ").append(text(node, "rib"))
                        .append("\n");
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return "Impossible de récupérer les bénéficiaires : " + e.getMessage();
        }
    }

    private String formatTransfers(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            if (!root.isArray() || root.isEmpty()) {
                return "Vous n'avez aucun virement enregistré.";
            }
            StringBuilder sb = new StringBuilder("Vous avez ")
                    .append(root.size()).append(" virement(s) :\n");
            int i = 1;
            for (JsonNode node : root) {
                sb.append(i++).append(". ")
                        .append(text(node, "amount")).append(" DH")
                        .append(" de ").append(text(node, "sourceRib"))
                        .append(" vers ").append(text(node, "destinationRib"))
                        .append(" (").append(text(node, "type")).append(")")
                        .append(" - statut : ").append(text(node, "state"))
                        .append("\n");
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return "Impossible de récupérer les virements : " + e.getMessage();
        }
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? "-" : value.asText();
    }
}
