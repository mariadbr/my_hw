package api.requests.steps;

import api.generators.RandomModelGenerator;
import api.models.CreateUserRequest;
import api.models.CreateUserResponse;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import common.helpers.StepLogger;
import common.storage.SessionStorage;

public class AdminSteps {
    public static CreateUserRequest createUserReturnRequest() {
        // Создание пользователя логируется внутри createUserReturnResponse().
        CreateUserRequest createUserRequest =
                RandomModelGenerator.generate(CreateUserRequest.class);

        createUserReturnResponse(createUserRequest);

        return createUserRequest;
    }

    public static CreateUserResponse createUserReturnResponse(CreateUserRequest createUserRequest) {
        return StepLogger.log("Admin creates user " + createUserRequest.getUsername(), () -> {
            CreateUserResponse response =
                    new ValidatedCrudRequester<CreateUserResponse>(
                            RequestSpecs.adminSpec(),
                            Endpoint.ADMIN_USERS,
                            ResponseSpecs.entityWasCreated())
                            .post(createUserRequest);
            SessionStorage.addUser(createUserRequest, response.getId());

            return response;
        });
    }

//        public static List<GetAllUsersResponse> getAllUsers() {
//            return new ValidatedCrudRequester<GetAllUsersResponse>(
//                    RequestSpecs.adminSpec(),
//                    Endpoint.ADMIN_USERS,
//                    ResponseSpecs.requestReturnsOK())
//                    .getList(new TypeRef<List<GetAllUsersResponse>>() {});
//        }

    public static void deleteById(long id) {
        StepLogger.log("Admin deletes user with id " + id, () -> {
            new CrudRequester(
                    RequestSpecs.adminSpec(),
                    Endpoint.ADMIN_USERS_ID,
                    ResponseSpecs.requestReturnsOK())
                    .delete(id);
        });
    }
}
