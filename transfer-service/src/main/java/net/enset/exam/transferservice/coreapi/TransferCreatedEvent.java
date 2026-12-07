package net.enset.exam.transferservice.coreapi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferCreatedEvent {

    private String id;
    private String sourceRib;
    private String destinationRib;
    private double amount;
    private TransferType type;
    private TransferState state;
}
