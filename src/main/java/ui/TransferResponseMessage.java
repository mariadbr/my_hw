package ui;

public enum TransferResponseMessage {
    APPROVED("Transfer approved and processed immediately"),
    BLOCKED("Transfer blocked due to fraud detection"),
    MANUAL_REVIEW_REQUIRED("Transfer requires manual review"),
    VERIFICATION_REQUIRED("Additional verification required");

    private final String value;

    TransferResponseMessage(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
