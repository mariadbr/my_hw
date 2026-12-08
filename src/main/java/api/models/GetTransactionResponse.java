package api.models;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
// @JsonIgnoreProperties(ignoreUnknown = true)
public class GetTransactionResponse extends BaseModel {
    private long id; // транзакции
    private float amount;
    private TransactionType type;
    private String timestamp;
    private Long relatedAccountId;
    private String status;
    private boolean fraudCheckRequired;
}
