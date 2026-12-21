/*************************************************
 * MailerSend Java SDK
 * https://github.com/mailersend/mailersend-java
 * 
 * @author MailerSend <support@mailersend.com>
 * https://mailersend.com
 **************************************************/
package com.mailersend.sdk.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import com.mailersend.sdk.MailerSend;
import com.mailersend.sdk.MailerSendResponse;
import com.mailersend.sdk.exceptions.MailerSendException;
import com.mailersend.sdk.tokens.Token;
import com.mailersend.sdk.tokens.TokenAdd;
import com.mailersend.sdk.tokens.TokenListResponse;
import com.mailersend.sdk.tokens.TokenScopes;
import com.mailersend.sdk.vcr.VcrRecorder;

public class TokensTest {

	@BeforeEach
	public void setupEach(TestInfo info) throws IOException
	{
		VcrRecorder.useRecording("TokensTest_" + info.getDisplayName());
	}
	
	@AfterEach
	public void afterEach() throws IOException
	{
		VcrRecorder.stopRecording();
	}
	
	
    /**
     * Test token creation
     */
    @Test
    public void testCreateToken() {
        
        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);
        
        try {
            
            TokenAdd token = ms.tokens().addBuilder()
                .name("Test token")
                .domainId(TestHelper.domainId)
                .addScope(TokenScopes.activityFull)
                .addScope(TokenScopes.analyticsFull)
                .addToken();
            
            System.out.println(token.id);
            System.out.println(token.name);
            
        } catch (MailerSendException e) {
            
            e.printStackTrace();
            fail();
        }
    }
    
    
    /**
     * Test token update (pause)
     */
    @Test
    public void updateToken() {
        
        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);
        
        try {
            Token token = ms.tokens().updateToken(TestHelper.tokenIdToPause, true);
            
            System.out.println(token.name);
            System.out.println(token.status);
            
        } catch (MailerSendException e) {
            
            e.printStackTrace();
            fail();
        }
    }
    
    
    /**
     * Test token deletion
     */
    @Test
    public void deleteToken() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        try {
            MailerSendResponse response = ms.tokens().deleteToken(TestHelper.tokenIdToDelete);

            System.out.println(response.responseStatusCode);

        } catch (MailerSendException e) {

            e.printStackTrace();
            fail();
        }
    }


    /**
     * Test retrieving a list of tokens - behavior: GET /token returns list
     */
    @Test
    public void testGetTokens() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        try {

            TokenListResponse response = ms.tokens().getTokens();

            assertNotNull(response);
            assertNotNull(response.tokens);
            assertTrue(response.tokens.length > 0);
            assertNotNull(response.tokens[0].id);

        } catch (MailerSendException e) {

            e.printStackTrace();
            fail();
        }
    }


    /**
     * Test retrieving a single token - behavior: GET /token/{id} returns token with scopes
     */
    @Test
    public void testGetToken() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        try {

            Token token = ms.tokens().getToken(TestHelper.tokenIdToPause);

            assertNotNull(token);
            assertNotNull(token.id);
            assertNotNull(token.scopes);
            assertTrue(token.scopes.length > 0);

        } catch (MailerSendException e) {

            e.printStackTrace();
            fail();
        }
    }


    /**
     * Test updating token name and status - behavior: PUT /token/{id}
     */
    @Test
    public void testUpdateTokenNameAndStatus() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        try {

            Token token = ms.tokens().updateToken(TestHelper.tokenIdToPause, "Updated Name", "pause");

            assertNotNull(token);
            assertEquals("Updated Name", token.name);
            assertEquals("pause", token.status);

        } catch (MailerSendException e) {

            e.printStackTrace();
            fail();
        }
    }


    /**
     * Test that updating token without name or status throws an exception
     */
    @Test
    public void testUpdateTokenWithoutNameOrStatus() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        MailerSendException ex = assertThrows(MailerSendException.class, () -> {
            ms.tokens().updateToken(TestHelper.tokenIdToPause, null, null);
        });

        assertEquals("At least one of name or status must be provided", ex.getMessage());
    }


    /**
     * Test that creating a token with a null name throws an exception
     */
    @Test
    public void testCreateTokenWithNullName() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        MailerSendException ex = assertThrows(MailerSendException.class, () -> {
            ms.tokens().addBuilder()
                .domainId(TestHelper.domainId)
                .addScope(TokenScopes.emailFull)
                .addToken();
        });

        assertEquals("Token name cannot be null or empty", ex.getMessage());
    }


    /**
     * Test that creating a token with an empty name throws an exception
     */
    @Test
    public void testCreateTokenWithEmptyName() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        MailerSendException ex = assertThrows(MailerSendException.class, () -> {
            ms.tokens().addBuilder()
                .name("   ")
                .domainId(TestHelper.domainId)
                .addScope(TokenScopes.emailFull)
                .addToken();
        });

        assertEquals("Token name cannot be null or empty", ex.getMessage());
    }


    /**
     * Test that creating a token with a name longer than 50 chars throws an exception
     */
    @Test
    public void testCreateTokenWithLongName() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        MailerSendException ex = assertThrows(MailerSendException.class, () -> {
            ms.tokens().addBuilder()
                .name("A".repeat(51))
                .domainId(TestHelper.domainId)
                .addScope(TokenScopes.emailFull)
                .addToken();
        });

        assertEquals("Token name cannot be longer than 50 characters", ex.getMessage());
    }


    /**
     * Test that creating a token with no scopes throws an exception
     */
    @Test
    public void testCreateTokenWithNoScopes() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        MailerSendException ex = assertThrows(MailerSendException.class, () -> {
            ms.tokens().addBuilder()
                .name("Valid Name")
                .domainId(TestHelper.domainId)
                .addToken();
        });

        assertEquals("At least one scope is required", ex.getMessage());
    }


    /**
     * Test that adding an invalid scope throws an exception
     */
    @Test
    public void testCreateTokenWithInvalidScope() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        MailerSendException ex = assertThrows(MailerSendException.class, () -> {
            ms.tokens().addBuilder()
                .name("Valid Name")
                .domainId(TestHelper.domainId)
                .addScope("invalid_scope_value")
                .addToken();
        });

        assertEquals("Scope is not valid", ex.getMessage());
    }


    /**
     * Test that quotes and backslashes in the name are JSON-escaped - behavior: the fixture only matches
     * the body {"name":"Name with \"quotes\" and \\ backslash"}
     */
    @Test
    public void testUpdateTokenNameIsJsonEscaped() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        String name = "Name with \"quotes\" and \\ backslash";

        try {

            Token token = ms.tokens().updateToken(TestHelper.tokenIdToPause, name, null);

            assertEquals(name, token.name);

        } catch (MailerSendException e) {

            e.printStackTrace();
            fail();
        }
    }


    /**
     * Test page() and limit() are sent - behavior: GET /token?page=2&limit=10
     */
    @Test
    public void testGetTokensWithPageAndLimit() {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        try {

            TokenListResponse response = ms.tokens().page(2).limit(10).getTokens();

            assertEquals(200, response.responseStatusCode);
            assertEquals(2, response.meta.currentPage);
            assertEquals(TestHelper.tokenIdToPause, response.tokens[0].id);
            assertEquals(TestHelper.domainId, response.tokens[0].domain.id);

        } catch (MailerSendException e) {

            e.printStackTrace();
            fail();
        }
    }


    /**
     * Test that the create response fields are read
     */
    @Test
    public void testCreateTokenReadsTheResponseFields() throws MailerSendException {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        CapturingHttpClient.install(201, "{\"data\":{\"id\":\"token-id-test\","
            + "\"accessToken\":\"[redacted]\",\"name\":\"Test token\",\"scopes\":[\"activity_full\"],"
            + "\"has_full\":false,\"has_only_sending\":true,\"preview\":\"mlsn.a1b2c3\",\"expires_at\":null,"
            + "\"created_at\":\"2022-08-19T13:25:53.000000Z\"}}");

        TokenAdd token = ms.tokens().addBuilder()
            .name("Test token")
            .addScope(TokenScopes.activityFull)
            .addToken();

        assertTrue(token.hasOnlySending);
        assertEquals("mlsn.a1b2c3", token.preview);
    }


    /**
     * Test that expires_at is sent when set
     */
    @Test
    public void testCreateTokenSendsExpiresAt() throws MailerSendException {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        CapturingHttpClient client = CapturingHttpClient.install(201, "{\"data\":{\"id\":\"token-id-test\","
            + "\"name\":\"Test token\",\"scopes\":[\"activity_full\"],\"expires_at\":\"2027-01-31\"}}");

        TokenAdd token = ms.tokens().addBuilder()
            .name("Test token")
            .addScope(TokenScopes.activityFull)
            .expiresAt("2027-01-31")
            .addToken();

        assertEquals(CapturingHttpClient.json("{'name':'Test token','expires_at':'2027-01-31','scopes':['activity_full']}"), client.lastBody());
        assertEquals("2027-01-31", token.expiresAt);
    }


    /**
     * Test that expires_at is not sent when not set
     */
    @Test
    public void testCreateTokenOmitsExpiresAtWhenNotSet() throws MailerSendException {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        CapturingHttpClient client = CapturingHttpClient.install(201, "{\"data\":{\"id\":\"token-id-test\","
            + "\"name\":\"Test token\",\"scopes\":[\"activity_full\"],\"expires_at\":null}}");

        TokenAdd token = ms.tokens().addBuilder()
            .name("Test token")
            .addScope(TokenScopes.activityFull)
            .addToken();

        assertFalse(client.lastBody().getAsJsonObject().has("expires_at"));
        assertNull(token.expiresAt);
    }


    /**
     * Test that the token response reads expires_at
     */
    @Test
    public void testGetTokenReadsExpiresAt() throws MailerSendException {

        MailerSend ms = new MailerSend();
        ms.setToken(TestHelper.validToken);

        CapturingHttpClient.install(200, "{\"data\":{\"id\":\"token-id-test\",\"name\":\"My Token\","
            + "\"status\":\"unpause\",\"scopes\":[\"email_full\"],\"expires_at\":\"2027-01-31\","
            + "\"created_at\":\"2022-08-19T13:25:53.000000Z\"}}");

        Token token = ms.tokens().getToken("token-id-test");

        assertEquals("2027-01-31", token.expiresAt);
    }
}
