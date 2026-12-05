package com.megaboreal.authentication.domain.port.in;

public interface ManageClientAccountUseCase {

	void verifyEmail(String token);

	void requestPasswordRecovery(String email);

	void resetPassword(String token, String newPassword);
}
