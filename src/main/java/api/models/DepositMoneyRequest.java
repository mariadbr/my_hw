package api.models;

import api.generators.GeneratingRule;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DepositMoneyRequest extends BaseModel {
    private long accountId;

    @GeneratingRule(minCents = 2, maxCents = 500000)
    private float amount;
}
