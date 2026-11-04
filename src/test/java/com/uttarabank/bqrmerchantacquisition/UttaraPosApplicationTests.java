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

	@Test
	void testPdfGeneration() {
		org.thymeleaf.spring6.SpringTemplateEngine templateEngine = new org.thymeleaf.spring6.SpringTemplateEngine();
		org.thymeleaf.templateresolver.ClassLoaderTemplateResolver resolver = new org.thymeleaf.templateresolver.ClassLoaderTemplateResolver();
		resolver.setPrefix("templates/");
		resolver.setSuffix(".html");
		resolver.setTemplateMode(org.thymeleaf.templatemode.TemplateMode.HTML);
		resolver.setCharacterEncoding("UTF-8");
		templateEngine.setTemplateResolver(resolver);

		org.thymeleaf.context.Context context = new org.thymeleaf.context.Context(java.util.Locale.ENGLISH);
		context.setVariable("logoDataUri", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==");
		context.setVariable("periodLabel", "August 2026");
		context.setVariable("generatedAtFormatted", "04 Nov 2026 10:00 AM");
		context.setVariable("records", java.util.Collections.emptyList());
		context.setVariable("totalTerminals", 0L);
		context.setVariable("totalActiveTerminals", 0L);

		String html = templateEngine.process("report/branch-monthly-pdf", context);
		Assertions.assertNotNull(html);
	}

}

