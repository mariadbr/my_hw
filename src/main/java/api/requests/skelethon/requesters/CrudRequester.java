package api.requests.skelethon.requesters;

import static io.restassured.RestAssured.given;

import api.models.BaseModel;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.HttpRequest;
import api.requests.skelethon.interfaces.CrudEndpointInterface;
import api.requests.skelethon.interfaces.GetAll;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import common.helpers.StepLogger;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

public class CrudRequester extends HttpRequest implements CrudEndpointInterface, GetAll {
    public CrudRequester(
            RequestSpecification requestSpecification,
            Endpoint endpoint,
            ResponseSpecification responseSpecification) {
        super(requestSpecification, endpoint, responseSpecification);
    }

    @Override
    public ValidatableResponse post(BaseModel model) {
        return StepLogger.log("POST запрос на " + endpoint.getUrl(), () -> {
            var body = model == null ? "" : model;

            return given()
                    .spec(requestSpecification)
                    .body(body)
                    .post(endpoint.getUrl())
                    .then()
                    .assertThat()
                    .spec(responseSpecification);
        });
    }

    public ValidatableResponse post() {
        return post(null);
    }

    @Override
    public ValidatableResponse get() {
        return StepLogger.log("GET запрос на " + endpoint.getUrl(), () -> {
            return given().spec(requestSpecification)
                    .get(endpoint.getUrl())
                    .then()
                    .assertThat()
                    .spec(responseSpecification);
        });
    }

    @Override
    public ValidatableResponse put(BaseModel model) {
        return StepLogger.log("PUT запрос на " + endpoint.getUrl() + " с телом " + model, () -> {
            return given().spec(requestSpecification)
                    .body(model)
                    .put(endpoint.getUrl())
                    .then()
                    .assertThat()
                    .spec(responseSpecification);
        });
    }

    @Override
    public ValidatableResponse getList() {
        return StepLogger.log("GET запрос на " + endpoint.getUrl(), () -> {
            return given().spec(requestSpecification)
                    .get(endpoint.getUrl())
                    .then()
                    .assertThat()
                    .spec(responseSpecification);
        });
    }

    @Override
    public ValidatableResponse getListById(long id) {
        return StepLogger.log("GET запрос на " + endpoint.getUrl() + " c id " + id, () -> {
            return given().spec(requestSpecification)
                    .pathParam("accountId", id)
                    .get(endpoint.getUrl())
                    .then()
                    .assertThat()
                    .spec(responseSpecification);
        });
    }

    @Override
    public ValidatableResponse delete(long id) {
        return StepLogger.log("DELETE запрос на " + endpoint.getUrl() + " с id " + id, () -> {
            return given().spec(RequestSpecs.adminSpec())
                    .pathParam("id", id)
                    .delete("/admin/users/{id}")
                    .then()
                    .assertThat()
                    .spec(ResponseSpecs.requestReturnsOK());
        });
    }
}
