package rs.rentme.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import rs.rentme.api.account.AccountRepository;
import rs.rentme.api.account.AccountRole;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class AccountRoleTests {

	@Container
	@ServiceConnection
	static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AccountRepository repository;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void registrationIgnoresAnAttemptToChooseAdmin() throws Exception {
		mockMvc.perform(post("/api/v1/auth/register")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"ana@example.com","password":"lozinka-1234","displayName":"Ana","role":"ADMIN"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("USER"));
	}

	@Test
	void ordinaryAccountCannotChangeRoles() throws Exception {
		register("pera@example.com");
		MockHttpSession session = login("pera@example.com");

		mockMvc.perform(put("/api/v1/accounts/role")
						.with(csrf())
						.session(session)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"pera@example.com","role":"ADMIN"}
								"""))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error").value("Nemaš ovlašćenje."));
	}

	@Test
	void adminPromotesAnotherAccountAndTheNewRoleAppliesOnTheNextLogin() throws Exception {
		register("moderator@example.com");
		register("joca@example.com");
		makeAdmin("moderator@example.com");

		MockHttpSession admin = login("moderator@example.com");
		mockMvc.perform(put("/api/v1/accounts/role")
						.with(csrf())
						.session(admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"joca@example.com","role":"ADMIN"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("ADMIN"));

		mockMvc.perform(get("/api/v1/me").session(login("joca@example.com")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("ADMIN"));
	}

	@Test
	void theLastAdminCannotBeRemoved() throws Exception {
		register("jedini@example.com");
		makeAdmin("jedini@example.com");
		for (var account : repository.findAll()) {
			if (account.getRole() == AccountRole.ADMIN && !account.getEmail().equals("jedini@example.com")) {
				account.setRole(AccountRole.USER);
				repository.save(account);
			}
		}

		mockMvc.perform(put("/api/v1/accounts/role")
						.with(csrf())
						.session(login("jedini@example.com"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"jedini@example.com","role":"USER"}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("Mora ostati bar jedan administrator."));
	}

	private void makeAdmin(String email) {
		jdbc.update("UPDATE account SET role = 'ADMIN' WHERE email = ?", email);
	}

	private void register(String email) throws Exception {
		mockMvc.perform(post("/api/v1/auth/register")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","password":"lozinka-1234","displayName":"Korisnik"}
								""".formatted(email)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("USER"));
	}

	private MockHttpSession login(String email) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","password":"lozinka-1234"}
								""".formatted(email)))
				.andExpect(status().isOk())
				.andReturn();
		return (MockHttpSession) result.getRequest().getSession(false);
	}
}
