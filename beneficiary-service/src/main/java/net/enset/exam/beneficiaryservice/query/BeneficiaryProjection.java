package net.enset.exam.beneficiaryservice.query;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.enset.exam.beneficiaryservice.coreapi.BeneficiaryCreatedEvent;
import net.enset.exam.beneficiaryservice.coreapi.GetAllBeneficiariesQuery;
import net.enset.exam.beneficiaryservice.coreapi.GetBeneficiaryByIdQuery;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        log.info("Projecting beneficiary {} into the query database", event.getId());
        repository.save(Beneficiary.builder()
                .id(event.getId())
                .nom(event.getNom())
                .prenom(event.getPrenom())
                .rib(event.getRib())
                .typePersonne(event.getTypePersonne())
                .build());
    }

    @QueryHandler
    public Beneficiary[] handle(GetAllBeneficiariesQuery query) {
        return repository.findAll().toArray(Beneficiary[]::new);
    }

    @QueryHandler
    public Beneficiary handle(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.getId()).orElse(null);
    }
}
