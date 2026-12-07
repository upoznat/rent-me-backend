package rs.rentme.api.account;

import java.util.UUID;

public record AccountResponse(UUID id, String email, String displayName, AccountRole role) {

	public static AccountResponse from(Account account) {
		return new AccountResponse(account.getId(), account.getEmail(), account.getDisplayName(), account.getRole());
	}
}
