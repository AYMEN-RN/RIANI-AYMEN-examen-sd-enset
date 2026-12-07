package net.enset.exam.beneficiaryservice.command;

import net.enset.exam.beneficiaryservice.coreapi.BeneficiaryCreatedEvent;
import net.enset.exam.beneficiaryservice.coreapi.CreateBeneficiaryCommand;
import net.enset.exam.beneficiaryservice.coreapi.PersonType;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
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
        validateRib(command.getRib());
        apply(BeneficiaryCreatedEvent.builder()
                .id(command.getId())
                .nom(command.getNom())
                .prenom(command.getPrenom())
                .rib(command.getRib())
                .typePersonne(command.getTypePersonne())
                .build());
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.typePersonne = event.getTypePersonne();
    }

    private void validateRib(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) {
            throw new IllegalArgumentException("RIB must contain exactly 24 numeric characters");
        }
    }
}
