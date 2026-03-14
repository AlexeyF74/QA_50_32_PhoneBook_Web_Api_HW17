package api_tests;

import dto.Contact;
import dto.ResponseMessageDto;
import dto.TokenDto;
import dto.User;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utils.BaseApi;

import java.io.IOException;

import static utils.ContactFactory.positiveContact;
import static utils.PropertiesReader.getProperty;

public class AddNewContactApiTests implements BaseApi {

    TokenDto token;

    @BeforeClass
    public void login() {
        User user = new User(
                getProperty("base.properties", "login"),
                getProperty("base.properties", "password")
        );

        RequestBody requestBody = RequestBody.create(GSON.toJson(user), JSON);

        Request request = new Request.Builder()
                .url(BASE_URL + LOGIN_URL)
                .post(requestBody)
                .build();

        try (Response response = OK_HTTP_CLIENT.newCall(request).execute()) {
            Assert.assertEquals(response.code(), 200, "Login status code is not 200");
            Assert.assertNotNull(response.body(), "Login response body is null");

            token = GSON.fromJson(response.body().string(), TokenDto.class);

            Assert.assertNotNull(token, "TokenDto is null");
            Assert.assertNotNull(token.getToken(), "Token is null");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void addNewContactPositiveApiTest() {
        Contact contact = positiveContact();

        try (Response response = sendAddContactRequest(contact, token.getToken())) {
            Assert.assertEquals(response.code(), 200);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void addNewContactPositiveApiTest2() {
        Contact contact = positiveContact();
        SoftAssert softAssert = new SoftAssert();

        try (Response response = sendAddContactRequest(contact, token.getToken())) {
            softAssert.assertEquals(response.code(), 200, "Validate status code");
            Assert.assertNotNull(response.body(), "Response body is null");

            ResponseMessageDto responseMessageDto = GSON.fromJson(
                    response.body().string(),
                    ResponseMessageDto.class
            );

            System.out.println(responseMessageDto);

            softAssert.assertNotNull(responseMessageDto, "ResponseMessageDto is null");
            softAssert.assertNotNull(responseMessageDto.getMessage(), "Response message is null");
            softAssert.assertTrue(
                    responseMessageDto.getMessage().contains("Contact was added!"),
                    "Validate success message"
            );

            softAssert.assertAll();
        } catch (IOException e) {
            e.printStackTrace();
            Assert.fail("Created exception");
        }
    }

    @Test
    public void addNewContactNegative_WO_Token_ApiTest() {
        Contact contact = positiveContact();

        try (Response response = sendAddContactRequest(contact, null)) {
            Assert.assertEquals(response.code(), 403);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void addNewContactNegative_Wrong_Token_ApiTest() {
        Contact contact = positiveContact();

        try (Response response = sendAddContactRequest(contact, "wrong_token")) {
            Assert.assertEquals(response.code(), 401, "Wrong status code for wrong token");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void addNewContactNegative_WO_Name_ApiTest() {
        Contact contact = positiveContact();
        contact.setName(null);

        try (Response response = sendAddContactRequest(contact, token.getToken())) {
            validateError(response, 400, "name");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void addNewContactNegative_WO_LastName_ApiTest() {
        Contact contact = positiveContact();
        contact.setLastName(null);

        try (Response response = sendAddContactRequest(contact, token.getToken())) {
            validateError(response, 400, "lastname");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Test
    public void addNewContactPositive_WO_Email_ApiTest() {
        Contact contact = positiveContact();
        contact.setEmail(null);

        try (Response response = sendAddContactRequest(contact, token.getToken())) {
            Assert.assertEquals(response.code(), 200);
            Assert.assertNotNull(response.body(), "Response body is null");

            ResponseMessageDto dto = GSON.fromJson(
                    response.body().string(),
                    ResponseMessageDto.class
            );

            Assert.assertNotNull(dto, "ResponseMessageDto is null");
            Assert.assertNotNull(dto.getMessage(), "Message is null");
            Assert.assertTrue(dto.getMessage().contains("Contact was added!"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
//    @Test
//    public void addNewContactNegative_WO_Email_ApiTest() {
//        Contact contact = positiveContact();
//        contact.setEmail(null);
//
//        try (Response response = sendAddContactRequest(contact, token.getToken())) {
//            String body = response.body() != null ? response.body().string() : "null";
//
//            System.out.println("========== WO_EMAIL START ==========");
//            System.out.println("STATUS = " + response.code());
//            System.out.println("BODY = " + body);
//            System.out.println("========== WO_EMAIL END ==========");
//
//            Assert.fail("Inspect WO_EMAIL response");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }
//    @Test
//    public void addNewContactNegative_WO_Email_ApiTest() {
//        Contact contact = positiveContact();
//        contact.setEmail(null);
//
//        try (Response response = sendAddContactRequest(contact, token.getToken())) {
//            validateError(response, 400, "email");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }

    @Test
    public void addNewContactNegative_Wrong_Email_ApiTest() {
        Contact contact = positiveContact();
        contact.setEmail("wrongEmail");

        try (Response response = sendAddContactRequest(contact, token.getToken())) {
            validateError(response, 400, "email");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Test
    public void addNewContactPositive_WO_Phone_ApiTest() {
        Contact contact = positiveContact();
        contact.setPhone(null);

        try (Response response = sendAddContactRequest(contact, token.getToken())) {
            Assert.assertEquals(response.code(), 200);
            Assert.assertNotNull(response.body(), "Response body is null");

            ResponseMessageDto dto = GSON.fromJson(
                    response.body().string(),
                    ResponseMessageDto.class
            );

            Assert.assertNotNull(dto, "ResponseMessageDto is null");
            Assert.assertNotNull(dto.getMessage(), "Message is null");
            Assert.assertTrue(dto.getMessage().contains("Contact was added!"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
//    @Test
//    public void addNewContactNegative_WO_Phone_ApiTest() {
//        Contact contact = positiveContact();
//        contact.setPhone(null);
//
//        try (Response response = sendAddContactRequest(contact, token.getToken())) {
//            String body = response.body() != null ? response.body().string() : "null";
//
//            System.out.println("========== WO_PHONE START ==========");
//            System.out.println("STATUS = " + response.code());
//            System.out.println("BODY = " + body);
//            System.out.println("========== WO_PHONE END ==========");
//
//            Assert.fail("Inspect WO_PHONE response");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }
//    @Test
//    public void addNewContactNegative_WO_Phone_ApiTest() {
//        Contact contact = positiveContact();
//        contact.setPhone(null);
//
//        try (Response response = sendAddContactRequest(contact, token.getToken())) {
//            validateError(response, 400, "phone");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }

    @Test
    public void addNewContactNegative_Wrong_Phone_ApiTest() {
        Contact contact = positiveContact();
        contact.setPhone("12345");

        try (Response response = sendAddContactRequest(contact, token.getToken())) {
            validateError(response, 400, "phone");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void addNewContactPositive_WO_Description_ApiTest() {
        Contact contact = positiveContact();
        contact.setDescription(null);

        try (Response response = sendAddContactRequest(contact, token.getToken())) {
            Assert.assertEquals(response.code(), 200);
            Assert.assertNotNull(response.body(), "Response body is null");

            ResponseMessageDto dto = GSON.fromJson(
                    response.body().string(),
                    ResponseMessageDto.class
            );

            Assert.assertNotNull(dto, "ResponseMessageDto is null");
            Assert.assertNotNull(dto.getMessage(), "Message is null");
            Assert.assertTrue(dto.getMessage().contains("Contact was added!"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Response sendAddContactRequest(Contact contact, String currentToken) throws IOException {
        RequestBody requestBody = RequestBody.create(GSON.toJson(contact), JSON);

        Request.Builder builder = new Request.Builder()
                .url(BASE_URL + ADD_NEW_CONTACT_URL)
                .post(requestBody);

        if (currentToken != null) {
            builder.addHeader(AUTH, currentToken);
        }

        Request request = builder.build();
        return OK_HTTP_CLIENT.newCall(request).execute();
    }

    private void validateError(Response response, int expectedStatus, String expectedTextPart) throws IOException {
        SoftAssert softAssert = new SoftAssert();

        softAssert.assertEquals(response.code(), expectedStatus, "Wrong status code");
        Assert.assertNotNull(response.body(), "Response body is null");

        String responseBody = response.body().string();
        System.out.println("Error response body = " + responseBody);

        softAssert.assertNotNull(responseBody, "Response body string is null");
        softAssert.assertFalse(responseBody.isBlank(), "Response body is empty");

        String bodyLower = responseBody.toLowerCase();

        softAssert.assertTrue(
                bodyLower.contains(expectedTextPart.toLowerCase()),
                "Expected text was not found in response body. Actual body: " + responseBody
        );

        softAssert.assertAll();
    }
}