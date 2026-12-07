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
public class ChangeTransferStatusCommand {

    @TargetAggregateIdentifier
    private String id;
    private TransferState newState;
}
