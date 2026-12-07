package net.enset.exam.beneficiaryservice.command;

import lombok.extern.slf4j.Slf4j;
import net.enset.exam.beneficiaryservice.coreapi.BeneficiaryCreatedEvent;
import net.enset.exam.beneficiaryservice.coreapi.CreateBeneficiaryCommand;
import net.enset.exam.beneficiaryservice.coreapi.PersonType;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
@Slf4j
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType typePersonne;

    public BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        log.info("Handling CreateBeneficiaryCommand [id={}]", command.getId());
        validateCommand(command);
        validateRib(command.getRib());
        apply(new BeneficiaryCreatedEvent(
                command.getId(),
                command.getNom(),
                command.getPrenom(),
                command.getRib(),
                command.getTypePersonne()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.typePersonne = event.getTypePersonne();
        log.info("BeneficiaryCreatedEvent applied [id={}]", this.id);
    }

    private void validateCommand(CreateBeneficiaryCommand command) {
        if (command.getId() == null || command.getId().isBlank()) {
            throw new IllegalArgumentException("Beneficiary id must not be null");
        }
        if (command.getNom() == null || command.getNom().isBlank()) {
            throw new IllegalArgumentException("Beneficiary nom must not be null");
        }
        if (command.getPrenom() == null || command.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Beneficiary prenom must not be null");
        }
        if (command.getTypePersonne() == null) {
            throw new IllegalArgumentException("Beneficiary typePersonne must not be null");
        }
    }

    private void validateRib(String rib) {
        log.debug("Validating RIB length={}", rib == null ? null : rib.length());
        if (rib == null || !rib.matches("\\d{24}")) {
            throw new IllegalArgumentException("RIB must contain exactly 24 numeric characters");
        }
        log.debug("RIB is valid");
    }
}
