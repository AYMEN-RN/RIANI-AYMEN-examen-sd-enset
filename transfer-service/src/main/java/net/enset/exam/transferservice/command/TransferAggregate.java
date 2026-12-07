package net.enset.exam.transferservice.command;

import lombok.extern.slf4j.Slf4j;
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
@Slf4j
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
        log.info("Handling CreateTransferCommand [id={}, amount={}]", command.getId(), command.getAmount());
        if (command.getId() == null || command.getId().isBlank()) {
            throw new IllegalArgumentException("Transfer id must not be null");
        }
        if (command.getSourceRib() == null || command.getSourceRib().isBlank()
                || command.getDestinationRib() == null || command.getDestinationRib().isBlank()
                || command.getType() == null) {
            throw new IllegalArgumentException("Source RIB, destination RIB and type are required");
        }
        if (!Double.isFinite(command.getAmount()) || command.getAmount() <= 100) {
            throw new IllegalArgumentException("Transfer amount must be greater than 100 DH");
        }
        checkSufficientBalance(command.getSourceRib(), command.getAmount());
        apply(new TransferCreatedEvent(
                command.getId(),
                command.getSourceRib(),
                command.getDestinationRib(),
                command.getAmount(),
                command.getType(),
                TransferState.PENDING));
    }

    @CommandHandler
    public void handle(ChangeTransferStatusCommand command) {
        log.info("Handling ChangeTransferStatusCommand [id={}, currentState={}, newState={}]",
                command.getId(), state, command.getNewState());
        if (command.getNewState() == null) {
            throw new IllegalArgumentException("Target state must not be null");
        }
        if (command.getNewState() == TransferState.EXECUTED
                && (state == TransferState.REJECTED || state == TransferState.CANCELED)) {
            throw new IllegalStateException(
                    "A transfer in state " + state + " cannot be set to EXECUTED");
        }
        apply(new TransferStatusChangedEvent(command.getId(), command.getNewState()));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.getId();
        this.sourceRib = event.getSourceRib();
        this.destinationRib = event.getDestinationRib();
        this.amount = event.getAmount();
        this.type = event.getType();
        this.state = event.getState();
        log.info("TransferCreatedEvent applied [id={}]", this.id);
    }

    @EventSourcingHandler
    public void on(TransferStatusChangedEvent event) {
        this.state = event.getNewState();
        log.info("TransferStatusChangedEvent applied [id={}, state={}]", this.id, this.state);
    }

    private void checkSufficientBalance(String sourceRib, double amount) {
        log.info("Checking simulated balance [sourceRib={}, amount={}, available={}]",
                sourceRib, amount, SIMULATED_BALANCE);
        if (amount > SIMULATED_BALANCE) {
            throw new IllegalArgumentException(
                    "Insufficient balance on RIB " + sourceRib
                            + ": requested " + amount + " DH, available " + SIMULATED_BALANCE + " DH");
        }
    }
}
