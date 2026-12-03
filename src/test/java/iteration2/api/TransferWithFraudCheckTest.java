package iteration2.api;

import api.generators.RandomModelGenerator;
import api.models.*;
import api.models.comparison.ModelAssertions;
import api.requests.steps.UserSteps;
import common.annotations.FraudCheckMock;
import common.annotations.TestVersion;
import common.annotations.UserSession;
import common.annotations.WithAccount;
import common.storage.SessionStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.within;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith({FraudCheckWireMockExtension.class})
public class TransferWithFraudCheckTest extends BaseTest{

    //Нужно ли передавать где не апрув "High risk transaction" ?


    @Test
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(
            status = "SUCCESS",
            decision = "APPROVED",
            riskScore = 0.2,
            reason = "Low risk transaction",
            requiresManualReview = false,
            additionalVerificationRequired = false
    )
    public void successfulTransferWithFraudCheckTest() {
        long firstUserAccountId = SessionStorage.getAccount().getId();
        long secondUserAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequestMockImage depositMoneyRequest = RandomModelGenerator.generate(DepositMoneyRequestMockImage.class);
        depositMoneyRequest.setAccountId(firstUserAccountId);
        UserSteps steps = SessionStorage.getSessionData().getSteps();
        steps.depositMoney(depositMoneyRequest);

        float transferAmount = (float) (depositMoneyRequest.getAmount() - 0.2); //есть ли случай, где эта генерация будет некорректным числом?
        TransferMoneyResponseMockImage transferResponse = steps.transferWithFraudCheck(firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
                .status("APPROVED")
                .message("Transfer approved and processed immediately")
                .amount(transferAmount)
                .senderAccountId(firstUserAccountId)
                .receiverAccountId(secondUserAccountId)
                .fraudRiskScore(0.2)
                .fraudReason("Low risk transaction")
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

    //second case (кодекс сделать, почему 500 ошибка?)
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

        float transferAmount = (float) (depositMoneyRequest.getAmount() - 0.2);
        TransferMoneyResponseMockImage transferResponse = steps.transferWithFraudCheck(firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
                .status("BLOCKED")
                .message("")
                .amount(transferAmount)
                .senderAccountId(firstUserAccountId)
                .receiverAccountId(secondUserAccountId)
                .fraudRiskScore(0.2)
                .fraudReason("Low risk transaction")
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

    // 3.1 case
    @Test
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

        float transferAmount = (float) (depositMoneyRequest.getAmount() - 0.2);
        TransferMoneyResponseMockImage transferResponse = steps.transferWithFraudCheck(firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
                .status("MANUAL_REVIEW_REQUIRED")
                .message("Transfer requires manual review")
                .amount(transferAmount)
                .senderAccountId(firstUserAccountId)
                .receiverAccountId(secondUserAccountId)
                .fraudRiskScore(0.2)
                .fraudReason("Low risk transaction")
                .requiresManualReview(false) //разнится, должен быть true ?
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

    //case 3.2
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

        float transferAmount = (float) (depositMoneyRequest.getAmount() - 0.2);
        TransferMoneyResponseMockImage transferResponse = steps.transferWithFraudCheck(firstUserAccountId, secondUserAccountId, transferAmount);

        assertNotNull(transferResponse);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
                .status("MANUAL_REVIEW_REQUIRED")
                .message("Transfer requires manual review")
                .amount(transferAmount)
                .senderAccountId(firstUserAccountId)
                .receiverAccountId(secondUserAccountId)
                .fraudRiskScore(0.2)
                .fraudReason("Low risk transaction")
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
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(decision = "VERIFICATION_REQUIRED")
    public void transferWithFraudCheckWithVerificationRequiredDecisionTest() {
        long senderAccountId = SessionStorage.getAccount().getId();
        long receiverAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequestMockImage depositRequest = RandomModelGenerator.generate(DepositMoneyRequestMockImage.class);
        depositRequest.setAccountId(senderAccountId);
        UserSteps senderSteps = SessionStorage.getSessionData().getSteps();
        senderSteps.depositMoney(depositRequest);

        float transferAmount = (float) (depositRequest.getAmount() - 0.2);
        TransferMoneyResponseMockImage response = senderSteps.transferWithFraudCheck(
                senderAccountId,
                receiverAccountId,
                transferAmount
        );

        assertNotNull(response);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
                .status("VERIFICATION_REQUIRED")
                .message("Additional verification required")
                .amount(transferAmount)
                .senderAccountId(senderAccountId)
                .receiverAccountId(receiverAccountId)
                .fraudRiskScore(0.2)
                .fraudReason("Low risk transaction")
                .requiresManualReview(false)
                .requiresVerification(false) // true?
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

        softly.assertThat(senderAccount.getBalance()).isCloseTo(depositRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance()).isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }

    @Test
    @TestVersion({"with_fraud_check"})
    @UserSession(value = 2)
    @WithAccount
    @FraudCheckMock(additionalVerificationRequired = true)
    public void transferWithFraudCheckWithAdditionalVerificationFlagTest() {
        long senderAccountId = SessionStorage.getAccount().getId();
        long receiverAccountId = SessionStorage.getAccount(2, 1).getId();

        DepositMoneyRequestMockImage depositRequest = RandomModelGenerator.generate(DepositMoneyRequestMockImage.class);
        depositRequest.setAccountId(senderAccountId);
        UserSteps senderSteps = SessionStorage.getSessionData().getSteps();
        senderSteps.depositMoney(depositRequest);

        float transferAmount = (float) (depositRequest.getAmount() - 0.2);
        TransferMoneyResponseMockImage response = senderSteps.transferWithFraudCheck(
                senderAccountId,
                receiverAccountId,
                transferAmount
        );

        assertNotNull(response);

        TransferMoneyResponseMockImage expectedResponse = TransferMoneyResponseMockImage.builder()
                .status("VERIFICATION_REQUIRED")
                .message("Additional verification required")
                .amount(transferAmount)
                .senderAccountId(senderAccountId)
                .receiverAccountId(receiverAccountId)
                .fraudRiskScore(0.2)
                .fraudReason("Low risk transaction")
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

        softly.assertThat(senderAccount.getBalance()).isCloseTo(depositRequest.getAmount(), within(MARGIN_OF_ERROR));
        softly.assertThat(receiverAccount.getBalance()).isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
    }
}
