package net.enset.exam.transferservice.command;

import lombok.RequiredArgsConstructor;
import net.enset.exam.transferservice.coreapi.ChangeStatusRequest;
import net.enset.exam.transferservice.coreapi.ChangeTransferStatusCommand;
import net.enset.exam.transferservice.coreapi.CreateTransferCommand;
import net.enset.exam.transferservice.coreapi.TransferRequest;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands")
@RequiredArgsConstructor
public class TransferCommandController {

    private final CommandGateway commandGateway;

    @PostMapping("/transfers")
    public CompletableFuture<ResponseEntity<String>> create(@RequestBody TransferRequest request) {
        String id = UUID.randomUUID().toString();
        CreateTransferCommand command = CreateTransferCommand.builder()
                .id(id)
                .sourceRib(request.getSourceRib())
                .destinationRib(request.getDestinationRib())
                .amount(request.getAmount())
                .type(request.getType())
                .build();
        return commandGateway.send(command)
                .thenApply(result -> ResponseEntity.ok(id));
    }

    @PutMapping("/transfers/{id}/status")
    public CompletableFuture<ResponseEntity<String>> changeStatus(@PathVariable String id,
                                                                 @RequestBody ChangeStatusRequest request) {
        ChangeTransferStatusCommand command = ChangeTransferStatusCommand.builder()
                .id(id)
                .newState(request.getState())
                .build();
        return commandGateway.send(command)
                .thenApply(result -> ResponseEntity.ok(id));
    }
}
