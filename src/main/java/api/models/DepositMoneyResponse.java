package api.models;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DepositMoneyResponse extends BaseModel {
    private long id;
    private String accountNumber;
    private float balance;
    private float depositAmount;
    private long transactionId;
}
