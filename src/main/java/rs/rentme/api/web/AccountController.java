package rs.rentme.api.web;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import rs.rentme.api.account.AccountResponse;
import rs.rentme.api.account.AccountService;
import rs.rentme.api.account.ChangeRoleRequest;

@RestController
@RequestMapping("/api/v1")
public class AccountController {

	private final AccountService accounts;

	public AccountController(AccountService accounts) {
		this.accounts = accounts;
	}

	@PutMapping("/accounts/role")
	public AccountResponse changeRole(@Valid @RequestBody ChangeRoleRequest request) {
		return AccountResponse.from(accounts.changeRole(request.email(), request.role()));
	}
}
