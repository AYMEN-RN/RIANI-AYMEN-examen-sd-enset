package net.enset.exam.transferservice.query;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.enset.exam.transferservice.coreapi.GetAllTransfersQuery;
import net.enset.exam.transferservice.coreapi.GetTransferByIdQuery;
import net.enset.exam.transferservice.coreapi.TransferCreatedEvent;
import net.enset.exam.transferservice.coreapi.TransferStatusChangedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransferProjection {

    private final TransferRepository repository;

    @EventHandler
    public void on(TransferCreatedEvent event) {
        log.info("Projecting new transfer {}", event.getId());
        repository.save(Transfer.builder()
                .id(event.getId())
                .sourceRib(event.getSourceRib())
                .destinationRib(event.getDestinationRib())
                .amount(event.getAmount())
                .type(event.getType())
                .state(event.getState())
                .build());
    }

    @EventHandler
    public void on(TransferStatusChangedEvent event) {
        log.info("Updating status of transfer {} to {}", event.getId(), event.getNewState());
        repository.findById(event.getId()).ifPresent(transfer -> {
            transfer.setState(event.getNewState());
            repository.save(transfer);
        });
    }

    @QueryHandler
    public Transfer[] handle(GetAllTransfersQuery query) {
        return repository.findAll().toArray(Transfer[]::new);
    }

    @QueryHandler
    public Transfer handle(GetTransferByIdQuery query) {
        return repository.findById(query.getId()).orElse(null);
    }
}
