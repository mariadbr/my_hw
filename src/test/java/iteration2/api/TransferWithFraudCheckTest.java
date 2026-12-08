package iteration2.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.within;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.models.DepositMoneyRequest;
import api.models.GetCustomerAccountsResponse;
import api.models.TransferWithFraudCheckResponse;
import api.models.UserBalanceDefaults;
import api.models.comparison.ModelAssertions;
import api.requests.steps.UserSteps;

import common.annotations.FraudCheckMock;
import common.annotations.TestVersion;
import common.annotations.UserSession;
import common.annotations.WithAccount;
import common.storage.SessionStorage;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import ui.TransferResponseMessage;
import ui.TransferResponseStatus;

import java.util.List;

@ExtendWith({FraudCheckWireMockExtension.class})
@Execution(ExecutionMode.SAME_THREAD)
public class TransferWithFraudCheckTest extends BaseTest {

    private static final double FRAUD_RISK_SCORE = 0.2;
    private static final String FRAUD_REASON = "Low risk transaction";

    @Test
    @TestVersion({"preprod_version"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock()
    public void successfulTransferWithFraudCheckTest() {
        long firstUserAccountId = SessionStorage.getAccount().getId();
        long secondUserAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(firstUserAccountId);
        UserSteps steps = SessionStorage.getSessionData().getSteps();
        steps.depositMoney(depositMoneyRequest);

        float transferAmount =
                RandomData.getRandomPositiveFloat(0.01f, depositMoneyRequest.getAmount() - 0.01f);
        TransferWithFraudCheckResponse transferResponse =
                steps.transferWithFraudCheck(
                        firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferWithFraudCheckResponse expectedResponse =
                TransferWithFraudCheckResponse.builder()
                        .status(TransferResponseStatus.APPROVED.value())
                        .message(TransferResponseMessage.APPROVED.value())
                        .amount(transferAmount)
                        .senderAccountId(firstUserAccountId)
                        .receiverAccountId(secondUserAccountId)
                        .fraudRiskScore(FRAUD_RISK_SCORE)
                        .fraudReason(FRAUD_REASON)
                        .requiresManualReview(false)
                        .requiresVerification(false)
                        .build();

        ModelAssertions.assertThatModels(expectedResponse, transferResponse).match();

        // доп гет проверки
        List<GetCustomerAccountsResponse> senderAccounts = steps.getAccounts();
        GetCustomerAccountsResponse senderAccount =
                senderAccounts.stream()
                        .filter(account -> account.getId() == firstUserAccountId)
                        .findFirst()
                        .orElseThrow();

        List<GetCustomerAccountsResponse> receiverAccounts =
                SessionStorage.getSessionData(2).getSteps().getAccounts();
        GetCustomerAccountsResponse receiverAccount =
                receiverAccounts.stream()
                        .filter(account -> account.getId() == secondUserAccountId)
                        .findFirst()
                        .orElseThrow();

        softly.assertThat(senderAccount.getBalance())
                .isCloseTo(
                        depositMoneyRequest.getAmount() - transferAmount, within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance())
                .isCloseTo(transferAmount, within(MARGIN_OF_ERROR));
    }

    @Test
    @TestVersion({"preprod_version"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(decision = "BLOCKED")
    public void transferWithFraudCheckWithBlockedDecisionTest() {
        long firstUserAccountId = SessionStorage.getAccount().getId();
        long secondUserAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(firstUserAccountId);
        UserSteps steps = SessionStorage.getSessionData().getSteps();
        steps.depositMoney(depositMoneyRequest);

        float transferAmount =
                RandomData.getRandomPositiveFloat(0.01f, depositMoneyRequest.getAmount() - 0.01f);
        TransferWithFraudCheckResponse transferResponse =
                steps.transferWithFraudCheck(
                        firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferWithFraudCheckResponse expectedResponse =
                TransferWithFraudCheckResponse.builder()
                        .status(TransferResponseStatus.BLOCKED.value())
                        .message(TransferResponseMessage.BLOCKED.value())
                        .amount(transferAmount)
                        .senderAccountId(firstUserAccountId)
                        .receiverAccountId(secondUserAccountId)
                        .fraudRiskScore(FRAUD_RISK_SCORE)
                        .fraudReason(FRAUD_REASON)
                        .requiresManualReview(false)
                        .requiresVerification(false)
                        .build();

        ModelAssertions.assertThatModels(expectedResponse, transferResponse).match();

        // доп гет проверки
        List<GetCustomerAccountsResponse> senderAccounts = steps.getAccounts();
        GetCustomerAccountsResponse senderAccount =
                senderAccounts.stream()
                        .filter(account -> account.getId() == firstUserAccountId)
                        .findFirst()
                        .orElseThrow();

        List<GetCustomerAccountsResponse> receiverAccounts =
                SessionStorage.getSessionData(2).getSteps().getAccounts();
        GetCustomerAccountsResponse receiverAccount =
                receiverAccounts.stream()
                        .filter(account -> account.getId() == secondUserAccountId)
                        .findFirst()
                        .orElseThrow();

        softly.assertThat(senderAccount.getBalance())
                .isCloseTo(depositMoneyRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance())
                .isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }

    @Test
    @TestVersion({"preprod_version"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(decision = "REVIEW_REQUIRED")
    @Tag("known-defect")
    @EnabledIfSystemProperty(
            named = "runKnownDefects",
            matches = "true",
            disabledReason = "preprod_version: REVIEW_REQUIRED returns requiresManualReview=false")
    public void transferWithFraudCheckWithReviewRequiredDecisionTest() {
        long firstUserAccountId = SessionStorage.getAccount().getId();
        long secondUserAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(firstUserAccountId);
        UserSteps steps = SessionStorage.getSessionData().getSteps();
        steps.depositMoney(depositMoneyRequest);

        float transferAmount =
                RandomData.getRandomPositiveFloat(0.01f, depositMoneyRequest.getAmount() - 0.01f);
        TransferWithFraudCheckResponse transferResponse =
                steps.transferWithFraudCheck(
                        firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferWithFraudCheckResponse expectedResponse =
                TransferWithFraudCheckResponse.builder()
                        .status(TransferResponseStatus.MANUAL_REVIEW_REQUIRED.value())
                        .message(TransferResponseMessage.MANUAL_REVIEW_REQUIRED.value())
                        .amount(transferAmount)
                        .senderAccountId(firstUserAccountId)
                        .receiverAccountId(secondUserAccountId)
                        .fraudRiskScore(FRAUD_RISK_SCORE)
                        .fraudReason(FRAUD_REASON)
                        .requiresManualReview(true)
                        .requiresVerification(false)
                        .build();

        ModelAssertions.assertThatModels(expectedResponse, transferResponse).match();

        // доп гет проверки
        List<GetCustomerAccountsResponse> senderAccounts = steps.getAccounts();
        GetCustomerAccountsResponse senderAccount =
                senderAccounts.stream()
                        .filter(account -> account.getId() == firstUserAccountId)
                        .findFirst()
                        .orElseThrow();

        List<GetCustomerAccountsResponse> receiverAccounts =
                SessionStorage.getSessionData(2).getSteps().getAccounts();
        GetCustomerAccountsResponse receiverAccount =
                receiverAccounts.stream()
                        .filter(account -> account.getId() == secondUserAccountId)
                        .findFirst()
                        .orElseThrow();

        softly.assertThat(senderAccount.getBalance())
                .isCloseTo(depositMoneyRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance())
                .isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }

    @Test
    @TestVersion({"preprod_version"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(requiresManualReview = true)
    public void transferWithFraudCheckWithRequiresManualReviewFlagTest() {
        long firstUserAccountId = SessionStorage.getAccount().getId();
        long secondUserAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(firstUserAccountId);
        UserSteps steps = SessionStorage.getSessionData().getSteps();
        steps.depositMoney(depositMoneyRequest);

        float transferAmount =
                RandomData.getRandomPositiveFloat(0.01f, depositMoneyRequest.getAmount() - 0.01f);
        TransferWithFraudCheckResponse transferResponse =
                steps.transferWithFraudCheck(
                        firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferWithFraudCheckResponse expectedResponse =
                TransferWithFraudCheckResponse.builder()
                        .status(TransferResponseStatus.MANUAL_REVIEW_REQUIRED.value())
                        .message(TransferResponseMessage.MANUAL_REVIEW_REQUIRED.value())
                        .amount(transferAmount)
                        .senderAccountId(firstUserAccountId)
                        .receiverAccountId(secondUserAccountId)
                        .fraudRiskScore(FRAUD_RISK_SCORE)
                        .fraudReason(FRAUD_REASON)
                        .requiresManualReview(true)
                        .requiresVerification(false)
                        .build();

        ModelAssertions.assertThatModels(expectedResponse, transferResponse).match();

        // доп гет проверки
        List<GetCustomerAccountsResponse> senderAccounts = steps.getAccounts();
        GetCustomerAccountsResponse senderAccount =
                senderAccounts.stream()
                        .filter(account -> account.getId() == firstUserAccountId)
                        .findFirst()
                        .orElseThrow();

        List<GetCustomerAccountsResponse> receiverAccounts =
                SessionStorage.getSessionData(2).getSteps().getAccounts();
        GetCustomerAccountsResponse receiverAccount =
                receiverAccounts.stream()
                        .filter(account -> account.getId() == secondUserAccountId)
                        .findFirst()
                        .orElseThrow();

        softly.assertThat(senderAccount.getBalance()).isEqualTo(depositMoneyRequest.getAmount());
        softly.assertThat(receiverAccount.getBalance()).isZero();
    }

    @Test
    @TestVersion({"preprod_version"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(decision = "VERIFICATION_REQUIRED")
    @Tag("known-defect")
    @EnabledIfSystemProperty(
            named = "runKnownDefects",
            matches = "true",
            disabledReason =
                    "preprod_version: VERIFICATION_REQUIRED returns requiresVerification=false")
    public void transferWithFraudCheckWithVerificationRequiredDecisionTest() {
        long senderAccountId = SessionStorage.getAccount().getId();
        long receiverAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(senderAccountId);
        UserSteps senderSteps = SessionStorage.getSessionData().getSteps();
        senderSteps.depositMoney(depositMoneyRequest);

        float transferAmount =
                RandomData.getRandomPositiveFloat(0.01f, depositMoneyRequest.getAmount() - 0.01f);
        TransferWithFraudCheckResponse response =
                senderSteps.transferWithFraudCheck(
                        senderAccountId, receiverAccountId, transferAmount);

        assertNotNull(response);

        TransferWithFraudCheckResponse expectedResponse =
                TransferWithFraudCheckResponse.builder()
                        .status(TransferResponseStatus.VERIFICATION_REQUIRED.value())
                        .message(TransferResponseMessage.VERIFICATION_REQUIRED.value())
                        .amount(transferAmount)
                        .senderAccountId(senderAccountId)
                        .receiverAccountId(receiverAccountId)
                        .fraudRiskScore(FRAUD_RISK_SCORE)
                        .fraudReason(FRAUD_REASON)
                        .requiresManualReview(false)
                        .requiresVerification(true)
                        .build();

        ModelAssertions.assertThatModels(expectedResponse, response).match();

        GetCustomerAccountsResponse senderAccount =
                senderSteps.getAccounts().stream()
                        .filter(account -> account.getId() == senderAccountId)
                        .findFirst()
                        .orElseThrow();
        GetCustomerAccountsResponse receiverAccount =
                SessionStorage.getSessionData(2).getSteps().getAccounts().stream()
                        .filter(account -> account.getId() == receiverAccountId)
                        .findFirst()
                        .orElseThrow();

        softly.assertThat(senderAccount.getBalance())
                .isCloseTo(depositMoneyRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance())
                .isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }

    @Test
    @TestVersion({"preprod_version"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(additionalVerificationRequired = true)
    @Tag("known-defect")
    @EnabledIfSystemProperty(
            named = "runKnownDefects",
            matches = "true",
            disabledReason =
                    "preprod_version: additionalVerificationRequired=true returns APPROVED")
    public void transferWithFraudCheckWithAdditionalVerificationFlagTest() {
        long senderAccountId = SessionStorage.getAccount().getId();
        long receiverAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(senderAccountId);
        UserSteps senderSteps = SessionStorage.getSessionData().getSteps();
        senderSteps.depositMoney(depositMoneyRequest);

        float transferAmount =
                RandomData.getRandomPositiveFloat(0.01f, depositMoneyRequest.getAmount() - 0.01f);
        TransferWithFraudCheckResponse response =
                senderSteps.transferWithFraudCheck(
                        senderAccountId, receiverAccountId, transferAmount);

        assertNotNull(response);

        TransferWithFraudCheckResponse expectedResponse =
                TransferWithFraudCheckResponse.builder()
                        .status(
                                TransferResponseStatus.VERIFICATION_REQUIRED
                                        .value()) // expected=VERIFICATION_REQUIRED, actual=APPROVED
                        .message(
                                TransferResponseMessage.VERIFICATION_REQUIRED
                                        .value()) // expected=Additional verification required,
                        // actual=Transfer approved and processed
                        // immediately
                        .amount(transferAmount)
                        .senderAccountId(senderAccountId)
                        .receiverAccountId(receiverAccountId)
                        .fraudRiskScore(FRAUD_RISK_SCORE)
                        .fraudReason(FRAUD_REASON)
                        .requiresManualReview(false)
                        .requiresVerification(true)
                        .build();

        ModelAssertions.assertThatModels(expectedResponse, response).match();

        GetCustomerAccountsResponse senderAccount =
                senderSteps.getAccounts().stream()
                        .filter(account -> account.getId() == senderAccountId)
                        .findFirst()
                        .orElseThrow();
        GetCustomerAccountsResponse receiverAccount =
                SessionStorage.getSessionData(2).getSteps().getAccounts().stream()
                        .filter(account -> account.getId() == receiverAccountId)
                        .findFirst()
                        .orElseThrow();

        softly.assertThat(senderAccount.getBalance())
                .isCloseTo(depositMoneyRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance())
                .isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }

    @Test
    @TestVersion({"preprod_version"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(delayMs = 20000)
    @Tag("known-defect")
    @EnabledIfSystemProperty(
            named = "runKnownDefects",
            matches = "true",
            disabledReason =
                    "preprod_version: 20s fraud service delay returns APPROVED"
                            + " instead of manual review")
    public void transferWithFraudCheckServiceTimeoutFallsBackToManualReviewTest() {
        assertFraudServiceFailureFallsBackToManualReview();
    }

    @Test
    @TestVersion({"preprod_version"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(serviceFault = FraudCheckMock.ServiceFault.CONNECTION_RESET)
    public void transferWithFraudCheckConnectionErrorFallsBackToManualReviewTest() {
        assertFraudServiceFailureFallsBackToManualReview();
    }

    @Test
    @TestVersion({"preprod_version"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(httpStatus = 503)
    public void transferWithFraudCheckNon200FallsBackToManualReviewTest() {
        assertFraudServiceFailureFallsBackToManualReview();
    }

    private void assertFraudServiceFailureFallsBackToManualReview() {
        long senderAccountId = SessionStorage.getAccount().getId();
        long receiverAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(senderAccountId);
        UserSteps senderSteps = SessionStorage.getSessionData().getSteps();
        senderSteps.depositMoney(depositMoneyRequest);

        float transferAmount =
                RandomData.getRandomPositiveFloat(0.01f, depositMoneyRequest.getAmount() - 0.01f);
        TransferWithFraudCheckResponse response =
                senderSteps.transferWithFraudCheck(
                        senderAccountId, receiverAccountId, transferAmount);

        assertNotNull(response);

        assertThat(response.getStatus())
                .isEqualTo(TransferResponseStatus.MANUAL_REVIEW_REQUIRED.value());
        assertThat(response.isRequiresManualReview()).isTrue();
        assertThat(response.isRequiresVerification()).isFalse();

        GetCustomerAccountsResponse senderAccount =
                senderSteps.getAccounts().stream()
                        .filter(account -> account.getId() == senderAccountId)
                        .findFirst()
                        .orElseThrow();
        GetCustomerAccountsResponse receiverAccount =
                SessionStorage.getSessionData(2).getSteps().getAccounts().stream()
                        .filter(account -> account.getId() == receiverAccountId)
                        .findFirst()
                        .orElseThrow();

        softly.assertThat(senderAccount.getBalance())
                .isCloseTo(depositMoneyRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance())
                .isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }
}
