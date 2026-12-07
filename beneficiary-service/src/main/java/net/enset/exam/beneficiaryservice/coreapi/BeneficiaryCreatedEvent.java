package net.enset.exam.beneficiaryservice.coreapi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryCreatedEvent {

    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType typePersonne;
}
