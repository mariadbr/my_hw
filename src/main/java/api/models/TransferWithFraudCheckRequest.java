package api.models;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferWithFraudCheckRequest extends BaseModel {
    private long senderAccountId;
    private long receiverAccountId;
    private float amount;
    private String description;
}
