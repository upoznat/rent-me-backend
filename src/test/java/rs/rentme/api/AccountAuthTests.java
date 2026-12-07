package rs.rentme.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import rs.rentme.api.account.AccountRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class AccountAuthTests {

	@Container
	@ServiceConnection
	static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AccountRepository accounts;

	@Test
	void registerLogsThePersonInAndStoresOnlyThePasswordHash() throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":" Ana@Example.com ","password":"lozinka-1234","displayName":" Ana "}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("ana@example.com"))
				.andExpect(jsonPath("$.displayName").value("Ana"))
				.andExpect(jsonPath("$.role").value("USER"))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.passwordHash").doesNotExist())
				.andReturn();

		String hash = accounts.findByEmail("ana@example.com").orElseThrow().getPasswordHash();
		assertThat(hash).doesNotContain("lozinka-1234");

		MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
		mockMvc.perform(get("/api/v1/me").session(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("ana@example.com"));
	}

	@Test
	void duplicateEmailIsRejected() throws Exception {
		register("pera@example.com", "lozinka-1234");

		mockMvc.perform(post("/api/v1/auth/register")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"Pera@Example.com","password":"druga-lozinka","displayName":"Pera"}
								"""))
				.andExpect(status().isConflict());
	}

	@Test
	void shortPasswordIsRejected() throws Exception {
		mockMvc.perform(post("/api/v1/auth/register")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"kratka@example.com","password":"123","displayName":"Kratka"}
								"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void loginWithTheWrongPasswordDoesNotStartASession() throws Exception {
		register("mica@example.com", "lozinka-1234");

		mockMvc.perform(post("/api/v1/auth/login")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"mica@example.com","password":"pogresna-lozinka"}
								"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error").value("E-mail ili lozinka nisu tačni."));

		mockMvc.perform(get("/api/v1/me"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void loginAndLogout() throws Exception {
		register("joca@example.com", "lozinka-1234");

		MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"Joca@Example.com","password":"lozinka-1234"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("USER"))
				.andReturn();

		MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
		mockMvc.perform(post("/api/v1/auth/logout").with(csrf()).session(session))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/v1/me").session(session))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void changingDataRequiresTheCsrfToken() throws Exception {
		mockMvc.perform(post("/api/v1/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"bez-tokena@example.com","password":"lozinka-1234","displayName":"Bez"}
								"""))
				.andExpect(status().isForbidden());
	}

	private void register(String email, String password) throws Exception {
		mockMvc.perform(post("/api/v1/auth/register")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","password":"%s","displayName":"Korisnik"}
								""".formatted(email, password)))
				.andExpect(status().isCreated());
	}
}
