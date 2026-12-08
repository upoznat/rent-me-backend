package rs.rentme.api.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangeRoleRequest(
		@NotBlank(message = "Unesi e-mail.")
		@Email(message = "E-mail nije ispravan.")
		@Size(max = 320, message = "E-mail je predugačak.")
		String email,
		@NotNull(message = "Izaberi ulogu.")
		AccountRole role
) {
	public ChangeRoleRequest {
		email = email == null ? null : email.trim();
	}
}
