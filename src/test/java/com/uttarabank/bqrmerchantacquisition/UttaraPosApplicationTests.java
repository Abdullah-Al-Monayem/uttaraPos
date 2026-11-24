package com.uttarabank.bqrmerchantacquisition;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class UttaraPosApplicationTests {

	@Test
	void testPasswordMatches() {
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		boolean matches = encoder.matches("123", "$2a$10$LwQn/RgkQ/JNzAczNYomNOZfohgwKwXz9dUCOJB160UhXJ78dpfsG");
		System.out.println(">>> PASSWORD MATCHES 123? " + matches);
		System.out.println(">>> GENERATED NEW HASH FOR 123: " + encoder.encode("123"));
		Assertions.assertTrue(matches, "Password hash must match 123");
	}

}

