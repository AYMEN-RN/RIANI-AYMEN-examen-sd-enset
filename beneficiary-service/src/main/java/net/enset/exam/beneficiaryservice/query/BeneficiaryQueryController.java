package net.enset.exam.beneficiaryservice.query;

import lombok.RequiredArgsConstructor;
import net.enset.exam.beneficiaryservice.coreapi.GetAllBeneficiariesQuery;
import net.enset.exam.beneficiaryservice.coreapi.GetBeneficiaryByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries")
@RequiredArgsConstructor
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/beneficiaries")
    public CompletableFuture<List<Beneficiary>> getAll() {
        return queryGateway.query(
                new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(Beneficiary[].class))
                .thenApply(java.util.Arrays::asList);
    }

    @GetMapping("/beneficiaries/{id}")
    public CompletableFuture<ResponseEntity<Beneficiary>> getById(@PathVariable String id) {
        return queryGateway.query(
                        new GetBeneficiaryByIdQuery(id),
                        ResponseTypes.instanceOf(Beneficiary.class))
                .thenApply(ResponseEntity::ofNullable);
    }
}
