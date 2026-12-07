package net.enset.exam.beneficiaryservice.command;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.enset.exam.beneficiaryservice.coreapi.BeneficiaryRequest;
import net.enset.exam.beneficiaryservice.coreapi.CreateBeneficiaryCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/commands")
@RequiredArgsConstructor
@Slf4j
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    @PostMapping("/beneficiaries")
    public ResponseEntity<String> create(@RequestBody BeneficiaryRequest request) {
        String id = UUID.randomUUID().toString();
        if (request.getNom() == null || request.getNom().isBlank()
                || request.getPrenom() == null || request.getPrenom().isBlank()
                || request.getRib() == null || !request.getRib().matches("[0-9]{24}")
                || request.getTypePersonne() == null) {
            return ResponseEntity.badRequest().body("Nom, prenom, RIB de 24 chiffres et typePersonne requis");
        }
        log.info("POST /commands/beneficiaries -> generated id={}", id);

        CreateBeneficiaryCommand command = new CreateBeneficiaryCommand(
                id,
                request.getNom(),
                request.getPrenom(),
                request.getRib(),
                request.getTypePersonne());

        commandGateway.sendAndWait(command);
        log.info("CreateBeneficiaryCommand [{}] handled successfully", id);

        return ResponseEntity.ok(id);
    }
}
