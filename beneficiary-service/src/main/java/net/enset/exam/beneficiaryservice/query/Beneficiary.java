package net.enset.exam.beneficiaryservice.query;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.enset.exam.beneficiaryservice.coreapi.PersonType;

@Entity
@Table(name = "beneficiaries")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Beneficiary {

    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;

    @Enumerated(EnumType.STRING)
    private PersonType typePersonne;
}
