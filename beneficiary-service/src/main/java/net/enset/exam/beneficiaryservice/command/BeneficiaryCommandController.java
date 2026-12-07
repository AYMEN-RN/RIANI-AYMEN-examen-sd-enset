package net.enset.exam.beneficiaryservice.command;

import lombok.RequiredArgsConstructor;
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
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    @PostMapping("/beneficiaries")
    public ResponseEntity<String> create(@RequestBody BeneficiaryRequest request) {
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateBeneficiaryCommand(
                id,
                request.getNom(),
                request.getPrenom(),
                request.getRib(),
                request.getTypePersonne()));
        return ResponseEntity.ok(id);
    }
}
