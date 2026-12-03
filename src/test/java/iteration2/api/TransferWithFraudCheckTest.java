package iteration2.api;

import api.generators.RandomModelGenerator;
import api.models.*;
import api.models.comparison.ModelAssertions;
import api.requests.steps.UserSteps;
import common.annotations.*;
import common.storage.SessionStorage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ui.TransferResponseMessage;
import ui.TransferResponseStatus;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.within;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith({FraudCheckWireMockExtension.class})
public class TransferWithFraudCheckTest extends BaseTest{

    private static final double FRAUD_RISK_SCORE = 0.2;
    private static final String FRAUD_REASON = "Low risk transaction";

    @Test
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock()
    public void successfulTransferWithFraudCheckTest() {
        long firstUserAccountId = SessionStorage.getAccount().getId();
        long secondUserAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequestMockImage depositMoneyRequest = RandomModelGenerator.generate(DepositMoneyRequestMockImage.class);
        depositMoneyRequest.setAccountId(firstUserAccountId);
        UserSteps steps = SessionStorage.getSessionData().getSteps();
        steps.depositMoney(depositMoneyRequest);

        float transferAmount = depositMoneyRequest.getAmount() / 2;
        TransferMoneyResponseMockImage transferResponse = steps.transferWithFraudCheck(firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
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

        //доп гет проверки
        List<GetCustomerAccountsResponse> senderAccounts = steps.getAccounts();
        GetCustomerAccountsResponse senderAccount = senderAccounts.stream()
                .filter(account -> account.getId() == firstUserAccountId)
                .findFirst()
                .orElseThrow();

        List<GetCustomerAccountsResponse> receiverAccounts = SessionStorage.getSessionData(2).getSteps().getAccounts();
        GetCustomerAccountsResponse receiverAccount = receiverAccounts.stream()
                .filter(account -> account.getId() == secondUserAccountId)
                .findFirst()
                .orElseThrow();

        softly.assertThat(senderAccount.getBalance()).isCloseTo(depositMoneyRequest.getAmount() - transferAmount, within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance()).isCloseTo(transferAmount, within(MARGIN_OF_ERROR));
    }

    @Test
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(decision = "BLOCKED")
    public void transferWithFraudCheckWithBlockedDecisionTest() {
        long firstUserAccountId = SessionStorage.getAccount().getId();
        long secondUserAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequestMockImage depositMoneyRequest = RandomModelGenerator.generate(DepositMoneyRequestMockImage.class);
        depositMoneyRequest.setAccountId(firstUserAccountId);
        UserSteps steps = SessionStorage.getSessionData().getSteps();
        steps.depositMoney(depositMoneyRequest);

        float transferAmount = depositMoneyRequest.getAmount() / 2;
        TransferMoneyResponseMockImage transferResponse = steps.transferWithFraudCheck(firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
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

        //доп гет проверки
        List<GetCustomerAccountsResponse> senderAccounts = steps.getAccounts();
        GetCustomerAccountsResponse senderAccount = senderAccounts.stream()
                .filter(account -> account.getId() == firstUserAccountId)
                .findFirst()
                .orElseThrow();

        List<GetCustomerAccountsResponse> receiverAccounts = SessionStorage.getSessionData(2).getSteps().getAccounts();
        GetCustomerAccountsResponse receiverAccount = receiverAccounts.stream()
                .filter(account -> account.getId() == secondUserAccountId)
                .findFirst()
                .orElseThrow();

        softly.assertThat(senderAccount.getBalance()).isCloseTo(depositMoneyRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance()).isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }

    @Test
    @Disabled("decision = REVIEW_REQUIRED возвращает requiresManualReview=false")
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(decision = "REVIEW_REQUIRED")
    public void transferWithFraudCheckWithReviewRequiredDecisionTest() {
        long firstUserAccountId = SessionStorage.getAccount().getId();
        long secondUserAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequestMockImage depositMoneyRequest = RandomModelGenerator.generate(DepositMoneyRequestMockImage.class);
        depositMoneyRequest.setAccountId(firstUserAccountId);
        UserSteps steps = SessionStorage.getSessionData().getSteps();
        steps.depositMoney(depositMoneyRequest);

        float transferAmount = depositMoneyRequest.getAmount() / 2;
        TransferMoneyResponseMockImage transferResponse = steps.transferWithFraudCheck(firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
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

        //доп гет проверки
        List<GetCustomerAccountsResponse> senderAccounts = steps.getAccounts();
        GetCustomerAccountsResponse senderAccount = senderAccounts.stream()
                .filter(account -> account.getId() == firstUserAccountId)
                .findFirst()
                .orElseThrow();

        List<GetCustomerAccountsResponse> receiverAccounts = SessionStorage.getSessionData(2).getSteps().getAccounts();
        GetCustomerAccountsResponse receiverAccount = receiverAccounts.stream()
                .filter(account -> account.getId() == secondUserAccountId)
                .findFirst()
                .orElseThrow();

        softly.assertThat(senderAccount.getBalance()).isCloseTo(depositMoneyRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance()).isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }

    @Test
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(requiresManualReview=true)
    public void transferWithFraudCheckWithRequiresManualReviewFlagTest() {
        long firstUserAccountId = SessionStorage.getAccount().getId();
        long secondUserAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequestMockImage depositMoneyRequest = RandomModelGenerator.generate(DepositMoneyRequestMockImage.class);
        depositMoneyRequest.setAccountId(firstUserAccountId);
        UserSteps steps = SessionStorage.getSessionData().getSteps();
        steps.depositMoney(depositMoneyRequest);

        float transferAmount = depositMoneyRequest.getAmount() / 2;
        TransferMoneyResponseMockImage transferResponse = steps.transferWithFraudCheck(firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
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

        //доп гет проверки
        List<GetCustomerAccountsResponse> senderAccounts = steps.getAccounts();
        GetCustomerAccountsResponse senderAccount = senderAccounts.stream()
                .filter(account -> account.getId() == firstUserAccountId)
                .findFirst()
                .orElseThrow();

        List<GetCustomerAccountsResponse> receiverAccounts = SessionStorage.getSessionData(2).getSteps().getAccounts();
        GetCustomerAccountsResponse receiverAccount = receiverAccounts.stream()
                .filter(account -> account.getId() == secondUserAccountId)
                .findFirst()
                .orElseThrow();

    }

    @Test
    @Disabled("decision = VERIFICATION_REQUIRED возвращает requiresVerification=false")
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(decision = "VERIFICATION_REQUIRED")
    public void transferWithFraudCheckWithVerificationRequiredDecisionTest() {
        long senderAccountId = SessionStorage.getAccount().getId();
        long receiverAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequestMockImage depositMoneyRequest = RandomModelGenerator.generate(DepositMoneyRequestMockImage.class);
        depositMoneyRequest.setAccountId(senderAccountId);
        UserSteps senderSteps = SessionStorage.getSessionData().getSteps();
        senderSteps.depositMoney(depositMoneyRequest);

        float transferAmount = depositMoneyRequest.getAmount() / 2;
        TransferMoneyResponseMockImage response = senderSteps.transferWithFraudCheck(senderAccountId, receiverAccountId, transferAmount);

        assertNotNull(response);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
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

        GetCustomerAccountsResponse senderAccount = senderSteps.getAccounts().stream()
                .filter(account -> account.getId() == senderAccountId)
                .findFirst()
                .orElseThrow();
        GetCustomerAccountsResponse receiverAccount = SessionStorage.getSessionData(2).getSteps().getAccounts().stream()
                .filter(account -> account.getId() == receiverAccountId)
                .findFirst()
                .orElseThrow();

        softly.assertThat(senderAccount.getBalance()).isCloseTo(depositMoneyRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance()).isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }

    @Test
    @Disabled("Флаг additionalVerificationRequired=true возвращает status=APPROVED и message=Transfer approved and processed immediately")
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(additionalVerificationRequired = true)
    public void transferWithFraudCheckWithAdditionalVerificationFlagTest() {
        long senderAccountId = SessionStorage.getAccount().getId();
        long receiverAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequestMockImage depositMoneyRequest = RandomModelGenerator.generate(DepositMoneyRequestMockImage.class);
        depositMoneyRequest.setAccountId(senderAccountId);
        UserSteps senderSteps = SessionStorage.getSessionData().getSteps();
        senderSteps.depositMoney(depositMoneyRequest);

        float transferAmount = depositMoneyRequest.getAmount() / 2;
        TransferMoneyResponseMockImage response = senderSteps.transferWithFraudCheck(
                senderAccountId,
                receiverAccountId,
                transferAmount
        );

        assertNotNull(response);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
                .status(TransferResponseStatus.VERIFICATION_REQUIRED.value()) //expected=VERIFICATION_REQUIRED, actual=APPROVED
                .message(TransferResponseMessage.VERIFICATION_REQUIRED.value()) //expected=Additional verification required, actual=Transfer approved and processed immediately
                .amount(transferAmount)
                .senderAccountId(senderAccountId)
                .receiverAccountId(receiverAccountId)
                .fraudRiskScore(FRAUD_RISK_SCORE)
                .fraudReason(FRAUD_REASON)
                .requiresManualReview(false)
                .requiresVerification(true)
                .build();

        ModelAssertions.assertThatModels(expectedResponse, response).match();

        GetCustomerAccountsResponse senderAccount = senderSteps.getAccounts().stream()
                .filter(account -> account.getId() == senderAccountId)
                .findFirst()
                .orElseThrow();
        GetCustomerAccountsResponse receiverAccount = SessionStorage.getSessionData(2).getSteps().getAccounts().stream()
                .filter(account -> account.getId() == receiverAccountId)
                .findFirst()
                .orElseThrow();

        softly.assertThat(senderAccount.getBalance()).isCloseTo(depositMoneyRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance()).isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }

    @Test
    @Disabled("При задержке ответа Fraud-сервиса на 20 секунд перевод возвращает APPROVED вместо MANUAL_REVIEW_REQUIRED. Ожидается fallback в ручную проверку")
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(delayMs = 20000)
    public void transferWithFraudCheckServiceTimeoutFallsBackToManualReviewTest() {
        assertFraudServiceFailureFallsBackToManualReview();
    }

    @Test
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(serviceFault = FraudCheckMock.ServiceFault.CONNECTION_RESET)
    public void transferWithFraudCheckConnectionErrorFallsBackToManualReviewTest() {
        assertFraudServiceFailureFallsBackToManualReview();
    }

    @Test
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(httpStatus = 503)
    public void transferWithFraudCheckNon200FallsBackToManualReviewTest() {
        assertFraudServiceFailureFallsBackToManualReview();
    }

    private void assertFraudServiceFailureFallsBackToManualReview() {
        long senderAccountId = SessionStorage.getAccount().getId();
        long receiverAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequestMockImage depositMoneyRequest = RandomModelGenerator.generate(DepositMoneyRequestMockImage.class);
        depositMoneyRequest.setAccountId(senderAccountId);
        UserSteps senderSteps = SessionStorage.getSessionData().getSteps();
        senderSteps.depositMoney(depositMoneyRequest);

        float transferAmount = depositMoneyRequest.getAmount() / 2;
        TransferMoneyResponseMockImage response = senderSteps.transferWithFraudCheck(
                senderAccountId,
                receiverAccountId,
                transferAmount
        );

        assertNotNull(response);

        assertThat(response.getStatus()).isEqualTo(TransferResponseStatus.MANUAL_REVIEW_REQUIRED.value());
        assertThat(response.isRequiresManualReview()).isTrue();
        assertThat(response.isRequiresVerification()).isFalse();

        GetCustomerAccountsResponse senderAccount = senderSteps.getAccounts().stream()
                .filter(account -> account.getId() == senderAccountId)
                .findFirst()
                .orElseThrow();
        GetCustomerAccountsResponse receiverAccount = SessionStorage.getSessionData(2).getSteps().getAccounts().stream()
                .filter(account -> account.getId() == receiverAccountId)
                .findFirst()
                .orElseThrow();

        softly.assertThat(senderAccount.getBalance()).isCloseTo(depositMoneyRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance()).isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }
}
