package net.enset.exam.transferservice.coreapi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTransferCommand {

    @TargetAggregateIdentifier
    private String id;
    private String sourceRib;
    private String destinationRib;
    private double amount;
    private TransferType type;
    private TransferState state;
}
