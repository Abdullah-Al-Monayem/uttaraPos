package com.uttarabank.bqrmerchantacquisition.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.session.SessionLimit;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.header.writers.ClearSiteDataHeaderWriter;
import org.springframework.security.web.header.writers.ClearSiteDataHeaderWriter.Directive;
import org.springframework.security.web.header.writers.CrossOriginEmbedderPolicyHeaderWriter.CrossOriginEmbedderPolicy;
import org.springframework.security.web.header.writers.CrossOriginOpenerPolicyHeaderWriter.CrossOriginOpenerPolicy;
import org.springframework.security.web.header.writers.CrossOriginResourcePolicyHeaderWriter.CrossOriginResourcePolicy;
import org.springframework.security.web.header.writers.DelegatingRequestMatcherHeaderWriter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.StaticHeadersWriter;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class SecurityConfig {

    private final com.uttarabank.bqrmerchantacquisition.authentication.security.CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;
    private final com.uttarabank.bqrmerchantacquisition.authentication.security.CustomAuthenticationFailureHandler customAuthenticationFailureHandler;
    private final com.uttarabank.bqrmerchantacquisition.authentication.security.DynamicSecurityContextFilter dynamicSecurityContextFilter;
    private final com.uttarabank.bqrmerchantacquisition.authentication.security.LoginRateLimitFilter loginRateLimitFilter;
    private final com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService systemConfigurationService;

    public SecurityConfig(@org.springframework.context.annotation.Lazy com.uttarabank.bqrmerchantacquisition.authentication.security.CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler,
                          @org.springframework.context.annotation.Lazy com.uttarabank.bqrmerchantacquisition.authentication.security.CustomAuthenticationFailureHandler customAuthenticationFailureHandler,
                          @org.springframework.context.annotation.Lazy com.uttarabank.bqrmerchantacquisition.authentication.security.DynamicSecurityContextFilter dynamicSecurityContextFilter,
                          @org.springframework.context.annotation.Lazy com.uttarabank.bqrmerchantacquisition.authentication.security.LoginRateLimitFilter loginRateLimitFilter,
                          @org.springframework.context.annotation.Lazy com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService systemConfigurationService) {
        this.customAuthenticationSuccessHandler = customAuthenticationSuccessHandler;
        this.customAuthenticationFailureHandler = customAuthenticationFailureHandler;
        this.dynamicSecurityContextFilter = dynamicSecurityContextFilter;
        this.loginRateLimitFilter = loginRateLimitFilter;
        this.systemConfigurationService = systemConfigurationService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
        requestHandler.setCsrfRequestAttributeName(null);

        http
            // 0. Rate Limiting & Dynamic Security Context
            .addFilterBefore(loginRateLimitFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(dynamicSecurityContextFilter, org.springframework.security.web.access.intercept.AuthorizationFilter.class)

            // 1. Enterprise Bank-Grade CSRF Protection
            .csrf(csrf -> csrf
                .csrfTokenRepository(new HttpSessionCsrfTokenRepository())
                .csrfTokenRequestHandler(requestHandler)
            )

            // 1.1 Bank-Grade CORS Configuration (Internal Network Safe)
            .cors(cors -> cors.configurationSource(request -> {
                org.springframework.web.cors.CorsConfiguration config = new org.springframework.web.cors.CorsConfiguration();
                config.setAllowedOriginPatterns(java.util.Collections.singletonList("*"));
                config.setAllowedMethods(java.util.Arrays.asList("GET", "POST", "OPTIONS"));
                config.setAllowedHeaders(java.util.Arrays.asList("Authorization", "Cache-Control", "Content-Type", "X-CSRF-TOKEN", "X-Requested-With"));
                config.setAllowCredentials(true);
                return config;
            }))

            // 2. HTTP Security Hardening Headers
            .headers(headers -> headers
                .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin) // Prevent Clickjacking
                .contentTypeOptions(org.springframework.security.config.Customizer.withDefaults()) // Send X-Content-Type-Options: nosniff to prevent MIME sniffing
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .crossOriginOpenerPolicy(coop -> coop.policy(CrossOriginOpenerPolicy.SAME_ORIGIN))
                .crossOriginEmbedderPolicy(coep -> coep.policy(CrossOriginEmbedderPolicy.REQUIRE_CORP))
                .crossOriginResourcePolicy(corp -> corp.policy(CrossOriginResourcePolicy.SAME_ORIGIN))
                // 'unsafe-inline' is required for script-src/style-src because the templates use ~84
                // inline onclick= handlers and inline <style> blocks across 20 pages - refactoring all
                // of those to external files/nonces is a much larger effort than this pass covers. Every
                // other directive is locked to 'self': no external CDNs, fonts, iframes or embeds exist
                // anywhere in this app (verified), so this still meaningfully blocks injected third-party
                // scripts/exfiltration hosts even though it can't stop an inline-script XSS payload.
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'self'; " +
                    "script-src 'self' 'unsafe-inline'; " +
                    "style-src 'self' 'unsafe-inline'; " +
                    "img-src 'self' data:; " +
                    "font-src 'self'; " +
                    "connect-src 'self'; " +
                    "object-src 'none'; " +
                    "base-uri 'self'; " +
                    "form-action 'self'; " +
                    "frame-ancestors 'self'"
                ))
                // No built-in DSL for this one; app doesn't use Flash/PDF cross-domain policy files, so deny it outright.
                .addHeaderWriter(new StaticHeadersWriter("X-Permitted-Cross-Domain-Policies", "none"))
                // Only wipe the browser's cache/cookies/storage on the logout response itself - applying this
                // globally would clear the session cookie on every request and log everyone out immediately.
                // Note: ClearSiteDataHeaderWriter only ever writes on HTTPS requests (request.isSecure()) -
                // it stays silent on plain HTTP, same safety behavior as HSTS. So this will show up in
                // production behind TLS but never during local plain-HTTP testing - that's expected, not a bug.
                .addHeaderWriter(new DelegatingRequestMatcherHeaderWriter(
                    request -> (request.getContextPath() + "/logout").equals(request.getRequestURI()),
                    new ClearSiteDataHeaderWriter(Directive.CACHE, Directive.COOKIES, Directive.STORAGE)
                ))
            )

            // 3. Strict Role & Permission-Based URL Authorization
            .authorizeHttpRequests(auth -> auth
                // Defense-in-depth: this app has no @PutMapping/@DeleteMapping/@PatchMapping anywhere
                // (all writes go through POST), so these methods are never legitimately needed. Denying
                // them outright, ahead of the permitAll rules below, closes off PUT-based file-write
                // attempts against static paths regardless of what Tomcat/DefaultServlet would otherwise do.
                .requestMatchers(HttpMethod.PUT, "/**").denyAll()
                .requestMatchers(HttpMethod.DELETE, "/**").denyAll()
                .requestMatchers(HttpMethod.PATCH, "/**").denyAll()
                .requestMatchers(HttpMethod.TRACE, "/**").denyAll()
                // Note: Spring's HttpMethod enum has no CONNECT value (it's a proxy-tunneling method,
                // never routed to an app server) - Tomcat itself already rejects it, nothing to add here.

                // Public Static Assets & Login & Root Entrypoint
                .requestMatchers("/", "/login", "/login/", "/login/admin", "/login/admin/", "/maintenance", "/maintenance/", "/error", "/error/**", "/css/**", "/js/**", "/images/**", "/vendor/**", "/favicon.ico").permitAll()

                // First login password change
                .requestMatchers("/force-change-password").authenticated()

                // System & User Administration
                .requestMatchers("/users/**").hasAnyAuthority("USER_VIEW", "USER_CREATE", "USER_EDIT", "USER_DELETE", "USER_IMPORT", "USER_UNLOCK", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")
                .requestMatchers("/roles/**").hasAnyAuthority("ROLE_VIEW", "ROLE_CREATE", "ROLE_EDIT", "ROLE_DELETE", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")
                .requestMatchers("/branches/**").hasAnyAuthority("BRANCH_VIEW", "BRANCH_CREATE", "BRANCH_EDIT", "BRANCH_DELETE", "BRANCH_IMPORT", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")
                .requestMatchers("/zones/**").hasAnyAuthority("ZONE_VIEW", "ZONE_CREATE", "ZONE_EDIT", "ZONE_DELETE", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")
                .requestMatchers("/configurations/**").hasAnyAuthority("CONFIG_VIEW", "CONFIG_EDIT", "SECURITY_MANAGE", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")

                // Notice & Circulars Management
                .requestMatchers("/admin/notices/**").hasAnyAuthority("NOTICE_CREATE", "NOTICE_EDIT", "NOTICE_DELETE", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")
                .requestMatchers("/notices/**").hasAnyAuthority("NOTICE_VIEW", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")

                // Card Division Operations (Export & Batch QR Upload)
                .requestMatchers("/export/**").hasAnyAuthority("ITCL_EXPORT", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")
                .requestMatchers("/reports/**").hasAnyAuthority("REPORT_VIEW", "REPORT_EXPORT", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")

                // Audit Logs
                .requestMatchers("/audit/**").hasAnyAuthority("AUDIT_VIEW", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")

                // Application Creation & Editing (Makers & Admins only - Checkers cannot create/edit/resubmit)
                .requestMatchers("/applications/create").hasAnyAuthority("APP_CREATE", "ADMIN", "ROLE_ADMIN", "SUPER_ADMIN", "ROLE_SUPER_ADMIN", "POS_ADMIN", "ROLE_POS_ADMIN", "CD_ADMIN", "ROLE_CD_ADMIN", "BRANCH_MAKER", "ROLE_BRANCH_MAKER")
                .requestMatchers("/applications/draft", "/applications/*/draft", "/applications/*/submit-draft").hasAnyAuthority("APP_CREATE", "APP_DRAFT", "APP_EDIT", "ADMIN", "ROLE_ADMIN", "SUPER_ADMIN", "ROLE_SUPER_ADMIN", "POS_ADMIN", "ROLE_POS_ADMIN", "CD_ADMIN", "ROLE_CD_ADMIN", "BRANCH_MAKER", "ROLE_BRANCH_MAKER")
                .requestMatchers("/applications/*/edit", "/applications/*/resubmit").hasAnyAuthority("APP_EDIT", "ADMIN", "ROLE_ADMIN", "SUPER_ADMIN", "ROLE_SUPER_ADMIN", "POS_ADMIN", "ROLE_POS_ADMIN", "CD_ADMIN", "ROLE_CD_ADMIN", "BRANCH_MAKER", "ROLE_BRANCH_MAKER")
                .requestMatchers(HttpMethod.POST, "/applications/*/terminals", "/applications/*/terminals/*/edit", "/applications/*/terminals/*/delete").hasAnyAuthority("APP_EDIT", "APP_CREATE", "APP_DELETE", "ADMIN", "ROLE_ADMIN", "SUPER_ADMIN", "ROLE_SUPER_ADMIN", "POS_ADMIN", "ROLE_POS_ADMIN", "CD_ADMIN", "ROLE_CD_ADMIN", "BRANCH_MAKER", "ROLE_BRANCH_MAKER")
                .requestMatchers(HttpMethod.POST, "/applications/*/terminals/*/reject").hasAnyAuthority("APP_APPROVE", "APP_CHECK", "ADMIN", "ROLE_ADMIN", "SUPER_ADMIN", "ROLE_SUPER_ADMIN", "POS_ADMIN", "ROLE_POS_ADMIN", "CD_ADMIN", "ROLE_CD_ADMIN", "BRANCH_CHECKER", "ROLE_BRANCH_CHECKER")

                // Stage 1: Branch Checker Authorization
                .requestMatchers(HttpMethod.POST, "/applications/*/authorize-branch")
                    .hasAnyAuthority("APP_CHECK", "BRANCH_CHECKER", "ROLE_BRANCH_CHECKER", "ADMIN", "ROLE_ADMIN", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")

                // Stage 2: POS Admin / Card Division Final Approval
                .requestMatchers(HttpMethod.POST, "/applications/*/approve")
                    .hasAnyAuthority("APP_APPROVE", "POS_ADMIN", "ROLE_POS_ADMIN", "CD_ADMIN", "ROLE_CD_ADMIN", "ADMIN", "ROLE_ADMIN", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")

                // Rejection (Branch Checker at SUBMITTED or POS Admin at AUTHORIZED_BY_BRANCH)
                .requestMatchers(HttpMethod.POST, "/applications/*/reject")
                    .hasAnyAuthority("APP_CHECK", "BRANCH_CHECKER", "ROLE_BRANCH_CHECKER", "APP_APPROVE", "POS_ADMIN", "ROLE_POS_ADMIN", "CD_ADMIN", "ROLE_CD_ADMIN", "ADMIN", "ROLE_ADMIN", "SUPER_ADMIN", "ROLE_SUPER_ADMIN")

                // Application Deletion
                .requestMatchers(HttpMethod.POST, "/applications/*/delete").hasAnyAuthority("APP_DELETE", "ADMIN", "ROLE_ADMIN", "SUPER_ADMIN", "ROLE_SUPER_ADMIN", "POS_ADMIN", "ROLE_POS_ADMIN", "CD_ADMIN", "ROLE_CD_ADMIN", "BRANCH_MAKER", "ROLE_BRANCH_MAKER")

                // General Authenticated Endpoints
                .requestMatchers("/applications/**", "/dashboard/**", "/profile/**", "/inventory/**", "/requisitions/**", "/pos-terminals/**").authenticated()
                .anyRequest().authenticated()
            )

            // 4. Form Login
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler(customAuthenticationSuccessHandler)
                .failureHandler(customAuthenticationFailureHandler)
                .permitAll()
            )

            // 5. Logout Handling
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            // 6. Access Denied & Session Security
            .exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/error/403")
            )
            .sessionManagement(session -> session
                .sessionFixation().migrateSession()
                .invalidSessionUrl("/login?expired=true")
                // Dynamic: re-read from system_configurations on every login, same pattern as the
                // session-timeout setting, instead of baking a fixed number in at startup - lets the
                // admin panel's "Max Concurrent Sessions" field take effect without a restart.
                .sessionConcurrency(concurrency -> concurrency
                    .maximumSessions((SessionLimit) authentication -> {
                        int max = 2;
                        try {
                            String val = systemConfigurationService.getConfigValue("SECURITY_MAX_CONCURRENT_SESSIONS", "2");
                            max = Integer.parseInt(val.trim());
                        } catch (Exception ignored) {}
                        return max;
                    })
                    .expiredUrl("/login?expired=true")
                )
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Required for maximumSessions() to work correctly: without this listener, Spring Security's
    // SessionRegistry is never told when a session is destroyed (timeout or invalidate()), so dead
    // sessions stay counted as "active" and can silently evict a user's still-active tab later on.
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }
}
