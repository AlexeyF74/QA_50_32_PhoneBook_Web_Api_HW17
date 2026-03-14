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
import utils.BaseApi;

import java.io.IOException;

import static utils.ContactFactory.positiveContact;
import static utils.PropertiesReader.getProperty;

public class DeleteContactApiTests implements BaseApi {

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
            Assert.assertEquals(response.code(), 200);
            Assert.assertNotNull(response.body());

            token = GSON.fromJson(response.body().string(), TokenDto.class);

            Assert.assertNotNull(token);
            Assert.assertNotNull(token.getToken());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void deleteContactPositiveApiTest() {
        Contact contact = positiveContact();

        String contactId = createContactAndReturnId(contact);
        Assert.assertNotNull(contactId, "Contact id is null");

        Request request = new Request.Builder()
                .url(BASE_URL + ADD_NEW_CONTACT_URL + "/" + contactId)
                .addHeader(AUTH, token.getToken())
                .delete()
                .build();

        try (Response response = OK_HTTP_CLIENT.newCall(request).execute()) {
            Assert.assertEquals(response.code(), 200);
            Assert.assertNotNull(response.body());

            ResponseMessageDto responseMessageDto = GSON.fromJson(
                    response.body().string(),
                    ResponseMessageDto.class
            );

            Assert.assertNotNull(responseMessageDto);
            Assert.assertNotNull(responseMessageDto.getMessage());
            Assert.assertTrue(
                    responseMessageDto.getMessage().toLowerCase().contains("deleted"),
                    "Actual message: " + responseMessageDto.getMessage()
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String createContactAndReturnId(Contact contact) {
        RequestBody requestBody = RequestBody.create(GSON.toJson(contact), JSON);

        Request request = new Request.Builder()
                .url(BASE_URL + ADD_NEW_CONTACT_URL)
                .addHeader(AUTH, token.getToken())
                .post(requestBody)
                .build();

        try (Response response = OK_HTTP_CLIENT.newCall(request).execute()) {
            Assert.assertEquals(response.code(), 200);
            Assert.assertNotNull(response.body());

            ResponseMessageDto responseMessageDto = GSON.fromJson(
                    response.body().string(),
                    ResponseMessageDto.class
            );

            Assert.assertNotNull(responseMessageDto);
            Assert.assertNotNull(responseMessageDto.getMessage());

            String message = responseMessageDto.getMessage();
            int index = message.lastIndexOf(":");

            return message.substring(index + 1).trim();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}