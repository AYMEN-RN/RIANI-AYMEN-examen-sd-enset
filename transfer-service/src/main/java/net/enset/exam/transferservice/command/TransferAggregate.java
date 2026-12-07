package net.enset.exam.transferservice.command;

import net.enset.exam.transferservice.coreapi.ChangeTransferStatusCommand;
import net.enset.exam.transferservice.coreapi.CreateTransferCommand;
import net.enset.exam.transferservice.coreapi.TransferCreatedEvent;
import net.enset.exam.transferservice.coreapi.TransferState;
import net.enset.exam.transferservice.coreapi.TransferStatusChangedEvent;
import net.enset.exam.transferservice.coreapi.TransferType;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class TransferAggregate {

    private static final double SIMULATED_BALANCE = 10000.0;

    @AggregateIdentifier
    private String id;
    private String sourceRib;
    private String destinationRib;
    private double amount;
    private TransferType type;
    private TransferState state;

    public TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.getAmount() <= 100) {
            throw new IllegalArgumentException("Transfer amount must be greater than 100 DH");
        }
        checkSufficientBalance(command.getSourceRib(), command.getAmount());
        apply(TransferCreatedEvent.builder()
                .id(command.getId())
                .sourceRib(command.getSourceRib())
                .destinationRib(command.getDestinationRib())
                .amount(command.getAmount())
                .type(command.getType())
                .state(TransferState.PENDING)
                .build());
    }

    @CommandHandler
    public void handle(ChangeTransferStatusCommand command) {
        if (command.getNewState() == TransferState.EXECUTED
                && (state == TransferState.REJECTED || state == TransferState.CANCELED)) {
            throw new IllegalStateException(
                    "A transfer in state " + state + " cannot be set to EXECUTED");
        }
        apply(TransferStatusChangedEvent.builder()
                .id(command.getId())
                .newState(command.getNewState())
                .build());
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.getId();
        this.sourceRib = event.getSourceRib();
        this.destinationRib = event.getDestinationRib();
        this.amount = event.getAmount();
        this.type = event.getType();
        this.state = event.getState();
    }

    @EventSourcingHandler
    public void on(TransferStatusChangedEvent event) {
        this.state = event.getNewState();
    }

    private void checkSufficientBalance(String sourceRib, double amount) {
        if (amount > SIMULATED_BALANCE) {
            throw new IllegalArgumentException(
                    "Insufficient balance on RIB " + sourceRib
                            + ": requested " + amount + " DH, available " + SIMULATED_BALANCE + " DH");
        }
    }
}
