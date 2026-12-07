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
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands")
@RequiredArgsConstructor
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    @PostMapping("/beneficiaries")
    public CompletableFuture<ResponseEntity<String>> create(@RequestBody BeneficiaryRequest request) {
        String id = UUID.randomUUID().toString();
        CreateBeneficiaryCommand command = CreateBeneficiaryCommand.builder()
                .id(id)
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .rib(request.getRib())
                .typePersonne(request.getTypePersonne())
                .build();
        return commandGateway.send(command)
                .thenApply(result -> ResponseEntity.ok(id));
    }
}
