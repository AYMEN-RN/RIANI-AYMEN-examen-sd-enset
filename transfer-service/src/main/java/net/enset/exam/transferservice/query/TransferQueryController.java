package net.enset.exam.transferservice.query;

import lombok.RequiredArgsConstructor;
import net.enset.exam.transferservice.coreapi.GetAllTransfersQuery;
import net.enset.exam.transferservice.coreapi.GetTransferByIdQuery;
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
public class TransferQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/transfers")
    public CompletableFuture<List<Transfer>> getAll() {
        return queryGateway.query(
                new GetAllTransfersQuery(),
                ResponseTypes.instanceOf(Transfer[].class))
                .thenApply(java.util.Arrays::asList);
    }

    @GetMapping("/transfers/{id}")
    public CompletableFuture<ResponseEntity<Transfer>> getById(@PathVariable String id) {
        return queryGateway.query(
                        new GetTransferByIdQuery(id),
                        ResponseTypes.instanceOf(Transfer.class))
                .thenApply(ResponseEntity::ofNullable);
    }
}
