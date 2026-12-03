package ui;

public enum TransferResponseStatus {
    APPROVED("APPROVED"),
    BLOCKED("BLOCKED"),
    MANUAL_REVIEW_REQUIRED("MANUAL_REVIEW_REQUIRED"),
    VERIFICATION_REQUIRED("VERIFICATION_REQUIRED");

    private final String value;

    TransferResponseStatus(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
