package api.models;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DepositMoneyRequestMockImage extends BaseModel{
    private long accountId;
    private float amount;
}
