package iteration2.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AlertMessage {
    DEPOSIT_AMOUNT_EXCEEDS_5000("Deposit amount exceeds the 5000 limit"),
    DEPOSIT_AMOUNT_MUST_BE_AT_LEAST_001("Deposit amount must be at least 0.01"),
    UNAUTHORIZED_ACCESS_TO_ACCOUNT("Unauthorized access to account"),
    INVALID_ACCOUNT_OR_AMOUNT("Invalid account or amount"),

    INVALID_TRANSFER_INSUFFICIENT_FUNDS_OR_INVALID_ACCOUNTS(
            "Invalid transfer: insufficient funds or invalid accounts"),
    TRANSFER_AMOUNT_CANNOT_EXCEED_10000("Transfer amount cannot exceed 10000"),
    INVALID_TRANSFER("Invalid transfer: insufficient funds or invalid accounts"),

    TRANSFER_SUCCESSFUL("Transfer successful"),
    PROFILE_UPDATED_SUCCESSFULLY("Profile updated successfully"),

    NAME_MUST_CONTAIN_TWO_WORDS("Name must contain two words with letters only");

    private final String message;
}
