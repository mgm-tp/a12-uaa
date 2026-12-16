// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security.internal;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import jakarta.inject.Inject;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.internal.LambdaUtils;
import com.mgmtp.a12.uaa.authentication.log.internal.LoggingFilter;
import com.mgmtp.a12.uaa.authentication.security.FilterRegistration;
import com.mgmtp.a12.uaa.authentication.security.UAASecurityConfigurer;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAADiscoveryAuthenticationEntryPoint;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAALoginEntryPoint;

@EnableWebSecurity
@Configuration
public class UAAGlobalSecurityConfiguration {

	static final Logger LOGGER = LoggerFactory.getLogger(UAAGlobalSecurityConfiguration.class.getCanonicalName() + ".UAA_Config");

	// The metadata endpoint for OAuth discovery is served at the servlet root. The trailing "/**" also
	// matches the bare endpoint and any resource-suffixed path, the same way the framework filter matches.
	static final String PROTECTED_RESOURCE_METADATA_CONTEXT = "/.well-known/oauth-protected-resource/**";

	@Inject
	protected AuthenticationProperties authenticationProperties;

	@Inject
	private Optional<List<UAASecurityConfigurer<?>>> uaaSecurityConfigurers;

	@Inject
	private Optional<UriAuthorizationFilterRegistration> uriAuthorizationFilterRegistration;

	@Inject
	private Optional<List<FilterRegistration>> filterRegistrations;

	@Bean
	public WebSecurityCustomizer webSecurityCustomizer() {
		return (web) -> {
			List<String> unsecuredUrls = authenticationProperties.getUnsecured().getUrls();
			LOGGER.info("Unsecured URLs [{}]. No UAA infrastructure applied.", StringUtils.join(unsecuredUrls, ","));
			if (!CollectionUtils.isEmpty(unsecuredUrls)) {
				unsecuredUrls.forEach(unsecuredUrl -> web.ignoring().requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(unsecuredUrl)));
			}
		};
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.anonymous(anonymous -> anonymous.disable());

		LOGGER.info("Configuring spring security with authentication: {}", StringUtils.join(authenticationProperties.getTypes(), ","));
		List<String> securedContexts = resolveSecuredContexts();
		//Setting stateless to make sure no modes needs session
		http.sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
		configureStandardFilters(http);

		uaaSecurityConfigurers
			.map(List::stream)
			.orElse(Stream.empty())
			.forEach(LambdaUtils.uncheckedConsumer(configurer -> http.with(configurer, Customizer.withDefaults())));

		uaaSecurityConfigurers
			.map(List::stream)
			.orElse(Stream.empty())
			.forEach(LambdaUtils.uncheckedConsumer(configurer -> {
				LOGGER.info("Configuring http security by [{}]", configurer.getClass().getName());
				configurer.configureHttpSecurity(http);
			}));

		List<String> permitAllUrls = new LinkedList<>(Arrays.asList(
			authenticationProperties.getContextPath() + "/uaa-authentication/selfconfigure",
			authenticationProperties.getContextPath() + "/uaa-authentication/tokenValid",
			authenticationProperties.getContextPath() + "/uaa-authentication/oauth2TokenValid",
			authenticationProperties.getContextPath() + "/uaa-authentication/authorize",
			authenticationProperties.getContextPath() + "/uaa-authentication/token",
			authenticationProperties.getContextPath() + "/uaa-authentication/exchangeAuthorizationCodeToToken/authorize",
			authenticationProperties.getContextPath() + "/uaa-authentication/exchangeAuthorizationCodeToToken"));
		// The protected-resource metadata endpoint (/.well-known/oauth-protected-resource) is served by
		// Spring Security's native filter, which short-circuits before authorization, so it needs no
		// permit-all entry here.
		LOGGER.info("PermitAll URLs [{}]. UAA infrastructure still applied but bypassed.", StringUtils.join(permitAllUrls, ","));
		http.authorizeHttpRequests(
			(authorizedHttpRequest) -> {
				permitAllUrls.forEach(
					permitAllUrl -> authorizedHttpRequest.requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(permitAllUrl)).permitAll());
				authorizedHttpRequest.anyRequest().authenticated();
			});

		securedContexts.forEach(
			(securedContext) -> http.securityMatchers(customizer -> {
				customizer.requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(securedContext));
			}));
		http
			.exceptionHandling(handling -> handling.accessDeniedHandler(uaaAccessDeniedHandler())
				.authenticationEntryPoint(resolveAuthenticationEntryPoint()))
			.requestCache(cache -> cache.disable())
			.csrf(csrf -> csrf.disable())
			.rememberMe(me -> me.disable());

		if (authenticationProperties.getCors().isEnabled()) {
			http.cors(cors -> cors.configurationSource(createUrlBasedCorsConfigurationSource()));
		} else {
			http.cors(cors -> cors.disable());
		}

		// Register uriAuthorizationFilterRegistration first then filterRegistrations
		uriAuthorizationFilterRegistration.ifPresent(obj -> obj.getFilterRegistrations().forEach(registration -> registerFilter(http, registration)));
		filterRegistrations.ifPresent(registrations -> registrations.forEach(registration -> registerFilter(http, registration)));

		http.addFilterAfter(new UAAHeaderFilter(authenticationProperties.getHeaderConfiguration()), AuthorizationFilter.class);

		LOGGER.info("Securing contexts [{}] with UAA", StringUtils.join(securedContexts, ","));

		return http.build();
	}

	private void registerFilter(HttpSecurity http, FilterRegistration registration) {
		LOGGER.info("Registering filter {} for context {}", registration.getFilter().getClass().getName(), registration.getContext());
		http.addFilterAfter(new DelegatingPathFilter(registration.getContext(), registration.getFilter()), AuthorizationFilter.class);
	}

	private ForbiddenAccessDeniedHandler uaaAccessDeniedHandler() {
		return new ForbiddenAccessDeniedHandler();
	}

	private UrlBasedCorsConfigurationSource createUrlBasedCorsConfigurationSource() {
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		CorsConfiguration configuration = createCorConfiguration();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	private CorsConfiguration createCorConfiguration() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(authenticationProperties.getCors().getAllowedOrigins());
		configuration.setAllowedMethods(authenticationProperties.getCors().getAllowedMethods());
		configuration.setAllowedHeaders(authenticationProperties.getCors().getAllowedHeaders());
		configuration.setExposedHeaders(authenticationProperties.getCors().getExposedHeaders());
		configuration.setAllowCredentials(authenticationProperties.getCors().getAllowCredentials());
		LOGGER.info("Configuring CORS [{}]", authenticationProperties.getCors());
		return configuration;
	}

	private String contextPath() {
		return "%s/**".formatted(authenticationProperties.getContextPath());
	}

	/**
	 * Collects the paths whose requests enter this security chain: the configured secured contexts and the
	 * UAA context path. When OAuth discovery is on, the protected-resource metadata endpoint is added too.
	 * That endpoint is served at the servlet root, not under the UAA context path, so the context-path
	 * matchers never reach it and the request would go unanswered (404) whenever the context path is not
	 * "/". Adding it here lets the discovery filter serve it regardless of the context path. The filter
	 * only exists when OAUTH2 is an authentication type, so the endpoint is added only then.
	 */
	List<String> resolveSecuredContexts() {
		List<String> securedContexts = new LinkedList<>(authenticationProperties.getSecuredContexts());
		securedContexts.add(contextPath());
		securedContexts.add(authenticationProperties.getContextPath() + "/uaa-authorization/**");
		if (authenticationProperties.getOauth2().getOauthDiscovery().isEnabled()
			&& authenticationProperties.getTypes().contains(AuthenticationType.OAUTH2)) {
			securedContexts.add(PROTECTED_RESOURCE_METADATA_CONTEXT);
		}
		return securedContexts;
	}

	/**
	 * Selects the entry point for unauthenticated requests. When OAuth discovery is enabled the
	 * response also carries the {@code resource_metadata} challenge, but keeps the existing
	 * {@link UAALoginEntryPoint} status and body for every authentication type. Otherwise the plain
	 * {@link UAALoginEntryPoint} is used.
	 */
	AuthenticationEntryPoint resolveAuthenticationEntryPoint() {
		int unauthorizedCode = authenticationProperties.getUnauthorizedCode();
		AuthenticationProperties.Oauth2Properties.OauthDiscovery discovery =
			authenticationProperties.getOauth2().getOauthDiscovery();
		if (discovery.isEnabled()) {
			AuthenticationEntryPoint discoveryEntryPoint =
				new UAADiscoveryAuthenticationEntryPoint(unauthorizedCode, discovery.getRealm());
			if (CollectionUtils.isNotEmpty(discovery.getPaths())) {
				// Discovery opted in for selected paths only: add the resource_metadata challenge on
				// those paths, and keep the plain login response everywhere else.
				return new PathSelectiveAuthenticationEntryPoint(
					PathSelectiveAuthenticationEntryPoint.pathMatcher(
						authenticationProperties.getContextPath(), discovery.getPaths()),
					discoveryEntryPoint,
					new UAALoginEntryPoint(unauthorizedCode));
			}
			return discoveryEntryPoint;
		}
		return new UAALoginEntryPoint(unauthorizedCode);
	}

	protected void configureStandardFilters(HttpSecurity http) {
		http
			.addFilterAfter(new LoggingFilter(), AuthorizationFilter.class);
	}

}
