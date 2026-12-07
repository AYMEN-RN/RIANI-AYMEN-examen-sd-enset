package net.enset.exam.beneficiaryservice.coreapi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryRequest {

    private String nom;
    private String prenom;
    private String rib;
    private PersonType typePersonne;
}
