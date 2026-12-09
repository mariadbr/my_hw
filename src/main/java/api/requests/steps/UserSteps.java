package api.requests.steps;

import api.generators.RandomModelGenerator;
import api.models.*;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import common.helpers.StepLogger;
import io.restassured.common.mapper.TypeRef;
import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class UserSteps {
    private String username;
    private String password;

    public CreateAccountResponse createAccount() {
        return StepLogger.log("User " + username + " creates account", () -> {
            return new ValidatedCrudRequester<CreateAccountResponse>(
                            RequestSpecs.authAsUser(username, password),
                            Endpoint.ACCOUNTS,
                            ResponseSpecs.entityWasCreated())
                    .post();
        });
    }

    public DepositMoneyResponse depositMoney(DepositMoneyRequest depositMoneyRequest) {
        return StepLogger.log("User " + username + " deposits money", () -> {
            return new ValidatedCrudRequester<DepositMoneyResponse>(
                            RequestSpecs.authAsUser(username, password),
                            Endpoint.ACCOUNTS_DEPOSIT,
                            ResponseSpecs.requestReturnsOK())
                    .post(depositMoneyRequest);
        });
    }

    public DepositMoneyResponse depositMaxDepositAmount(long accountId) {
        return StepLogger.log(
                "User " + username + " deposits maximum amount to account " + accountId, () -> {
                    DepositMoneyRequest depositMoneyRequest =
                            RandomModelGenerator.generate(DepositMoneyRequest.class);
                    depositMoneyRequest.setAccountId(accountId);
                    depositMoneyRequest.setAmount(
                            UserBalanceDefaults.MAX_DEPOSIT_AMOUNT.getAmount());

                    return new ValidatedCrudRequester<DepositMoneyResponse>(
                                    RequestSpecs.authAsUser(username, password),
                                    Endpoint.ACCOUNTS_DEPOSIT,
                                    ResponseSpecs.requestReturnsOK())
                            .post(depositMoneyRequest);
                });
    }

    public TransferMoneyResponse transferMoney(TransferMoneyRequest transferMoneyRequest) {
        return StepLogger.log("User " + username + " transfers money", () -> {
            return new ValidatedCrudRequester<TransferMoneyResponse>(
                            RequestSpecs.authAsUser(username, password),
                            Endpoint.ACCOUNTS_TRANSFER,
                            ResponseSpecs.requestReturnsOK())
                    .post(transferMoneyRequest);
        });
    }

    public GetCustomerProfileResponse updateProfile(UpdateCustomerProfileRequest request) {
        return StepLogger.log("User " + username + " updates profile", () -> {
            return new ValidatedCrudRequester<GetCustomerProfileResponse>(
                            RequestSpecs.authAsUser(username, password),
                            Endpoint.UPDATE_CUSTOMER_PROFILE,
                            ResponseSpecs.requestReturnsOK())
                    .put(request);
        });
    }

    public GetCustomerProfileResponse getProfile() {
        return StepLogger.log("User " + username + " gets profile", () -> {
            return new ValidatedCrudRequester<GetCustomerProfileResponse>(
                            RequestSpecs.authAsUser(username, password),
                            Endpoint.GET_CUSTOMER_PROFILE,
                            ResponseSpecs.requestReturnsOK())
                    .get();
        });
    }

    public List<GetCustomerAccountsResponse> getAccounts() {
        return StepLogger.log("User " + username + " gets all accounts", () -> {
            return new ValidatedCrudRequester<GetCustomerAccountsResponse>(
                            RequestSpecs.authAsUser(username, password),
                            Endpoint.CUSTOMER_ACCOUNTS,
                            ResponseSpecs.requestReturnsOK())
                    .getList(new TypeRef<List<GetCustomerAccountsResponse>>() {});
        });
    }

    public List<GetTransactionResponse> getTransactions(long id) {
        return StepLogger.log("User " + username + " gets transactions for account " + id, () -> {
            return new ValidatedCrudRequester<GetTransactionResponse>(
                            RequestSpecs.authAsUser(username, password),
                            Endpoint.ACCOUNT_TRANSACTIONS,
                            ResponseSpecs.requestReturnsOK())
                    .getListById(id, new TypeRef<List<GetTransactionResponse>>() {});
        });
    }

    public TransferWithFraudCheckResponse transferWithFraudCheck(
            Long senderAccountId, Long receiverAccountId, float amount) {
        return StepLogger.log("User " + username + " transfers money with fraud check", () -> {
            TransferWithFraudCheckRequest transferRequest =
                    TransferWithFraudCheckRequest.builder()
                            .senderAccountId(senderAccountId)
                            .receiverAccountId(receiverAccountId)
                            .amount(amount)
                            .description("Test transfer with fraud check")
                            .build();

            return new ValidatedCrudRequester<TransferWithFraudCheckResponse>(
                            RequestSpecs.authAsUser(username, password),
                            Endpoint.TRANSFER_WITH_FRAUD_CHECK,
                            ResponseSpecs.requestReturnsOK())
                    .post(transferRequest);
        });
    }
}
