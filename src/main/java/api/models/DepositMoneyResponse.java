package api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class DepositMoneyResponse extends BaseModel{
    private long id;
    private String accountNumber;
    private float balance;
    private List<GetTransactionResponse> transactions;
}
