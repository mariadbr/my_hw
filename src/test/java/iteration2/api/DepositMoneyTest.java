package iteration2.api;

import api.dao.AccountDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.models.*;
import api.models.comparison.ModelAssertions;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.AdminSteps;
import api.requests.steps.DataBaseSteps;
import api.requests.steps.UserSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import common.annotations.TestVersion;
import common.helpers.StepLogger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

public class DepositMoneyTest extends BaseTest {
    @ValueSource(
            floats = {
                // positive cases
                0.01f,
                4999.99f,
                5000.0f
            })
    @ParameterizedTest
    @TestVersion({"preprod_version"})
    public void checkBoundaryValuesDepositPositiveCases(float amount) {
        // создать юзера
        CreateUserRequest createUserRequest = AdminSteps.createUserReturnRequest();

        // создать аккаунт
        CreateAccountResponse createAccountResponse =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .createAccount();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(createAccountResponse.getId());
        depositMoneyRequest.setAmount(amount);

        // депозит денег
        DepositMoneyResponse depositMoneyResponse =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .depositMoney(depositMoneyRequest);

        ModelAssertions.assertThatModels(depositMoneyRequest, depositMoneyResponse).match();

        softly.assertThat(depositMoneyResponse.getId()).isEqualTo(createAccountResponse.getId());
        softly.assertThat(depositMoneyResponse.getTransactionId()).isPositive();

        GetTransactionResponse transaction =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .getTransactions(createAccountResponse.getId())
                        .getFirst();
        softly.assertThat(transaction.getId()).isEqualTo(depositMoneyResponse.getTransactionId());
        softly.assertThat(transaction.getAmount()).isEqualTo(amount);
        softly.assertThat(transaction.getType()).isEqualTo(TransactionType.DEPOSIT);
        softly.assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.COMPLETED.name());
        softly.assertThat(transaction.isFraudCheckRequired()).isFalse();

        DaoAndModelAssertions.assertThat(
                        transaction, DataBaseSteps.getTransactionById(transaction.getId()))
                .match();

        // проверка
        List<GetCustomerAccountsResponse> list =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .getAccounts();

        GetCustomerAccountsResponse account =
                list.stream()
                        .filter(
                                getCustomerAccountsResponse ->
                                        getCustomerAccountsResponse.getId()
                                                == createAccountResponse.getId())
                        .findFirst()
                        .orElseThrow();

        softly.assertThat(account.getBalance()).isEqualTo(amount);
        softly.assertThat(
                        new UserSteps(
                                        createUserRequest.getUsername(),
                                        createUserRequest.getPassword())
                                .getTransactions(account.getId()))
                .isNotEmpty();

        // проверка через бд
        AccountDao accountDao =
                DataBaseSteps.getAccountByAccountNumber(createAccountResponse.getAccountNumber());

        DaoAndModelAssertions.assertThat(depositMoneyResponse, accountDao).match();
    }

    @ParameterizedTest
    @ValueSource(floats = {5000.01f})
    @TestVersion({"preprod_version"})
    public void checkBoundaryValuesDepositNegativeCase(float amount) {
        // создать юзера
        CreateUserRequest createUserRequest = AdminSteps.createUserReturnRequest();

        // создать аккаунт
        CreateAccountResponse createAccountResponse =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .createAccount();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(createAccountResponse.getId());
        depositMoneyRequest.setAmount(amount);

        // депозит денег
        StepLogger.log(
                "Пополнение на " + amount + " сверх лимита 5000 отклоняется с HTTP 400",
                () -> {
                    new CrudRequester(
                                    RequestSpecs.authAsUser(
                                            createUserRequest.getUsername(),
                                            createUserRequest.getPassword()),
                                    Endpoint.ACCOUNTS_DEPOSIT,
                                    ResponseSpecs.requestReturnsBadRequestWithMessage(
                                            AlertMessage.DEPOSIT_AMOUNT_EXCEEDS_5000.getMessage()))
                            .post(depositMoneyRequest);
                });

        // проверка
        List<GetCustomerAccountsResponse> getCustomerAccountResponseList =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .getAccounts();

        GetCustomerAccountsResponse account =
                getCustomerAccountResponseList.stream()
                        .filter(
                                getCustomerAccountsResponse ->
                                        getCustomerAccountsResponse.getId()
                                                == createAccountResponse.getId())
                        .findFirst()
                        .orElseThrow();

        softly.assertThat(account.getBalance())
                .isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
        softly.assertThat(
                        new UserSteps(
                                        createUserRequest.getUsername(),
                                        createUserRequest.getPassword())
                                .getTransactions(account.getId()))
                .isEmpty();
        softly.assertThat(account.getId()).isEqualTo(createAccountResponse.getId());

        // проверка через бд
        AccountDao accountDao =
                DataBaseSteps.getAccountByAccountNumber(createAccountResponse.getAccountNumber());

        DaoAndModelAssertions.assertThat(createAccountResponse, accountDao).match();
    }

    @Test
    @TestVersion({"preprod_version"})
    public void userCannotDepositNegativeAmountIntoOwnAccount() {
        // создать юзера
        CreateUserRequest createUserRequest = AdminSteps.createUserReturnRequest();

        // создать аккаунт
        CreateAccountResponse createAccountResponse =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .createAccount();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(createAccountResponse.getId());
        depositMoneyRequest.setAmount(RandomData.getRandomNegativeFloat());

        // депозит денег
        StepLogger.log("Пополнение на отрицательную сумму отклоняется с HTTP 400", () -> {
            new CrudRequester(
                            RequestSpecs.authAsUser(
                                    createUserRequest.getUsername(),
                                    createUserRequest.getPassword()),
                            Endpoint.ACCOUNTS_DEPOSIT,
                            ResponseSpecs.requestReturnsBadRequestWithMessage(
                                    AlertMessage.INVALID_ACCOUNT_OR_AMOUNT.getMessage()))
                    .post(depositMoneyRequest);
        });

        // проверка
        List<GetCustomerAccountsResponse> getCustomerAccountsResponseList =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .getAccounts();

        GetCustomerAccountsResponse account =
                getCustomerAccountsResponseList.stream()
                        .filter(
                                getCustomerAccountResponse ->
                                        getCustomerAccountResponse.getId()
                                                == createAccountResponse.getId())
                        .findFirst()
                        .orElseThrow();

        softly.assertThat(account.getBalance())
                .isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
        softly.assertThat(
                        new UserSteps(
                                        createUserRequest.getUsername(),
                                        createUserRequest.getPassword())
                                .getTransactions(account.getId()))
                .isEmpty();
        softly.assertThat(account.getId()).isEqualTo(createAccountResponse.getId());

        // проверка через бд
        AccountDao accountDao =
                DataBaseSteps.getAccountByAccountNumber(createAccountResponse.getAccountNumber());

        DaoAndModelAssertions.assertThat(createAccountResponse, accountDao).match();
    }

    @Test
    @TestVersion({"preprod_version"})
    public void userCannotDepositAmountIntoSomeonesAccount() {
        // создать 1 юзера
        CreateUserRequest createFirstUserRequest = AdminSteps.createUserReturnRequest();

        // создать аккаунт 1 юзера
        CreateAccountResponse createFirstUserAccountResponse =
                new UserSteps(
                                createFirstUserRequest.getUsername(),
                                createFirstUserRequest.getPassword())
                        .createAccount();

        // создать 2 юзера
        CreateUserRequest createSecondUserRequest = AdminSteps.createUserReturnRequest();

        // создать аккаунт 2 юзера
        CreateAccountResponse createSecondUserAccountResponse =
                new UserSteps(
                                createSecondUserRequest.getUsername(),
                                createSecondUserRequest.getPassword())
                        .createAccount();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(createSecondUserAccountResponse.getId());

        // депозит
        StepLogger.log("Пополнение чужого счёта отклоняется с HTTP 403", () -> {
            new CrudRequester(
                            RequestSpecs.authAsUser(
                                    createFirstUserRequest.getUsername(),
                                    createFirstUserRequest.getPassword()),
                            Endpoint.ACCOUNTS_DEPOSIT,
                            ResponseSpecs.requestReturnsForbidden(
                                    AlertMessage.UNAUTHORIZED_ACCESS_TO_ACCOUNT.getMessage()))
                    .post(depositMoneyRequest);
        });

        // проверка аккаунта 1 юзера
        List<GetCustomerAccountsResponse> firstUserGetCustomerAccountsResponseList =
                new UserSteps(
                                createFirstUserRequest.getUsername(),
                                createFirstUserRequest.getPassword())
                        .getAccounts();

        softly.assertThat(firstUserGetCustomerAccountsResponseList.getFirst().getBalance())
                .isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
        softly.assertThat(
                        new UserSteps(
                                        createFirstUserRequest.getUsername(),
                                        createFirstUserRequest.getPassword())
                                .getTransactions(createFirstUserAccountResponse.getId()))
                .isEmpty();
        softly.assertThat(firstUserGetCustomerAccountsResponseList.getFirst().getId())
                .isEqualTo(createFirstUserAccountResponse.getId());

        // проверка аккаунта 2 юзера
        List<GetCustomerAccountsResponse> secondUserGetCustomerAccountsResponseList =
                new UserSteps(
                                createSecondUserRequest.getUsername(),
                                createSecondUserRequest.getPassword())
                        .getAccounts();

        softly.assertThat(secondUserGetCustomerAccountsResponseList.getFirst().getBalance())
                .isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());
        softly.assertThat(
                        new UserSteps(
                                        createSecondUserRequest.getUsername(),
                                        createSecondUserRequest.getPassword())
                                .getTransactions(createSecondUserAccountResponse.getId()))
                .isEmpty();
        softly.assertThat(secondUserGetCustomerAccountsResponseList.getFirst().getId())
                .isEqualTo(createSecondUserAccountResponse.getId());

        // проверка через бд
        AccountDao firstUserAccountDao =
                DataBaseSteps.getAccountByAccountNumber(
                        createFirstUserAccountResponse.getAccountNumber());

        DaoAndModelAssertions.assertThat(createFirstUserAccountResponse, firstUserAccountDao)
                .match();

        AccountDao secondUserAccountDao =
                DataBaseSteps.getAccountByAccountNumber(
                        createSecondUserAccountResponse.getAccountNumber());

        DaoAndModelAssertions.assertThat(createSecondUserAccountResponse, secondUserAccountDao)
                .match();
    }

    @Test
    @TestVersion({"preprod_version"})
    public void userCannotDepositAmountIntoNonExistentAccount() {
        // создать юзера
        CreateUserRequest createUserRequest = AdminSteps.createUserReturnRequest();

        // создать аккаунт
        CreateAccountResponse createAccountResponse =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .createAccount();

        DepositMoneyRequest depositMoneyRequest =
                RandomModelGenerator.generate(DepositMoneyRequest.class);
        depositMoneyRequest.setAccountId(Long.MAX_VALUE);

        // депозит денег
        StepLogger.log("Пополнение несуществующего счёта отклоняется с HTTP 403", () -> {
            new CrudRequester(
                            RequestSpecs.authAsUser(
                                    createUserRequest.getUsername(),
                                    createUserRequest.getPassword()),
                            Endpoint.ACCOUNTS_DEPOSIT,
                            ResponseSpecs.requestReturnsForbidden(
                                    AlertMessage.UNAUTHORIZED_ACCESS_TO_ACCOUNT.getMessage()))
                    .post(depositMoneyRequest);
        });

        // проверка
        List<GetCustomerAccountsResponse> getCustomerAccountsResponseList =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .getAccounts();

        softly.assertThat(getCustomerAccountsResponseList.getFirst().getId())
                .isEqualTo(createAccountResponse.getId());
        softly.assertThat(
                        new UserSteps(
                                        createUserRequest.getUsername(),
                                        createUserRequest.getPassword())
                                .getTransactions(createAccountResponse.getId()))
                .isEmpty();
        softly.assertThat(getCustomerAccountsResponseList.getFirst().getBalance())
                .isEqualTo(UserBalanceDefaults.INITIAL_BALANCE.getAmount());

        // проверка через бд
        AccountDao accountDao =
                DataBaseSteps.getAccountByAccountNumber(createAccountResponse.getAccountNumber());

        DaoAndModelAssertions.assertThat(createAccountResponse, accountDao).match();
    }
}
