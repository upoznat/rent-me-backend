package rs.rentme.api.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import rs.rentme.api.account.Account;
import rs.rentme.api.account.AccountResponse;
import rs.rentme.api.account.AccountService;
import rs.rentme.api.account.AccountUser;
import rs.rentme.api.account.InvalidCredentialsException;
import rs.rentme.api.account.LoginRequest;
import rs.rentme.api.account.RegisterRequest;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

	private final AccountService accounts;
	private final AuthenticationManager authenticationManager;
	private final SecurityContextRepository securityContextRepository;

	public AuthController(AccountService accounts, AuthenticationManager authenticationManager,
			SecurityContextRepository securityContextRepository) {
		this.accounts = accounts;
		this.authenticationManager = authenticationManager;
		this.securityContextRepository = securityContextRepository;
	}

	@PostMapping("/auth/register")
	public ResponseEntity<AccountResponse> register(@Valid @RequestBody RegisterRequest request,
			HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
		Account account = accounts.register(request);
		establishSession(new AccountUser(account), httpRequest, httpResponse);
		return ResponseEntity.status(HttpStatus.CREATED).body(AccountResponse.from(account));
	}

	@PostMapping("/auth/login")
	public AccountResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest,
			HttpServletResponse httpResponse) {
		Authentication authentication;
		try {
			authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
					AccountService.normalizeEmail(request.email()), request.password()));
		}
		catch (AuthenticationException exception) {
			throw new InvalidCredentialsException();
		}
		AccountUser user = (AccountUser) authentication.getPrincipal();
		establishSession(user, httpRequest, httpResponse);
		return AccountResponse.from(user.getAccount());
	}

	@GetMapping("/me")
	public AccountResponse me(Authentication authentication) {
		AccountUser user = (AccountUser) authentication.getPrincipal();
		return AccountResponse.from(user.getAccount());
	}

	private void establishSession(AccountUser user, HttpServletRequest request, HttpServletResponse response) {
		Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
				user, user.getPassword(), user.getAuthorities());
		SecurityContext context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(authentication);
		SecurityContextHolder.setContext(context);
		securityContextRepository.saveContext(context, request, response);
	}
}
