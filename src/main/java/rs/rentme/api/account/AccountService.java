package rs.rentme.api.account;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService implements UserDetailsService {

	private final AccountRepository accounts;
	private final PasswordEncoder passwordEncoder;

	public AccountService(AccountRepository accounts, PasswordEncoder passwordEncoder) {
		this.accounts = accounts;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public Account register(RegisterRequest request) {
		String email = normalizeEmail(request.email());
		if (accounts.existsByEmail(email)) {
			throw new EmailTakenException();
		}
		Account account = new Account();
		account.setId(UUID.randomUUID());
		account.setEmail(email);
		account.setPasswordHash(passwordEncoder.encode(request.password()));
		account.setDisplayName(request.displayName());
		account.setRole(AccountRole.USER);
		account.setCreatedAt(Instant.now());
		return accounts.save(account);
	}

	@Transactional
	public Account changeRole(String email, AccountRole role) {
		Account account = accounts.findByEmail(normalizeEmail(email)).orElseThrow(AccountNotFoundException::new);
		if (account.getRole() == AccountRole.ADMIN && role == AccountRole.USER
				&& accounts.countByRole(AccountRole.ADMIN) <= 1) {
			throw new LastAdminException();
		}
		account.setRole(role);
		return accounts.save(account);
	}

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		return accounts.findByEmail(normalizeEmail(email))
				.map(AccountUser::new)
				.orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
	}

	public static String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
