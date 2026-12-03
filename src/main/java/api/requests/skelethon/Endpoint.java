package api.requests.skelethon;

import api.models.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Endpoint {
    ADMIN_USERS(
            "/admin/users",
            CreateUserRequest.class,
            CreateUserResponse.class
    ),
    AUTH_LOGIN(
            "/auth/login",
            LoginUserRequest.class,
            LoginUserResponse.class
    ),
    ACCOUNTS(
            "/accounts",
            BaseModel.class,
            CreateAccountResponse.class
    ),
    ACCOUNTS_DEPOSIT(
            "/accounts/deposit",
            DepositMoneyRequest.class,
            DepositMoneyResponse.class
    ),
    ACCOUNTS_TRANSFER(
            "/accounts/transfer",
            TransferMoneyRequest.class,
            TransferMoneyResponse.class
    ),
    UPDATE_CUSTOMER_PROFILE(
            "/customer/profile",
            UpdateCustomerProfileRequest.class,
            UpdateCustomerProfileResponse.class
    ),
    GET_CUSTOMER_PROFILE(
            "/customer/profile",
            BaseModel.class,
            GetCustomerProfileResponse.class
    ),
    //список
    CUSTOMER_ACCOUNTS(
            "/customer/accounts",
            BaseModel.class,
            GetCustomerAccountsResponse.class
    ),
    ACCOUNT_TRANSACTIONS(
            "/accounts/{accountId}/transactions",
            BaseModel.class,
            GetTransactionResponse.class
    ),
    ADMIN_USERS_ID(
            "/admin/users/{id}",
            BaseModel.class,
            BaseModel.class
    ),
    TRANSFER_WITH_FRAUD_CHECK(
            "/accounts/transfer-with-fraud-check",
            TransferMoneyRequestMockImage.class,
            TransferMoneyResponseMockImage.class
    ),
    FRAUD_CHECK_STATUS(
            "/accounts/fraud-check/{transactionId}",
            BaseModel.class,
            FraudCheckResponse.class
    );


    private final String url;
    private final Class<? extends BaseModel> requestModel;
    private final Class<? extends BaseModel> responseModel;
}
