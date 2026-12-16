// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security.internal;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Oauth2Properties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAADiscoveryAuthenticationEntryPoint;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAALoginEntryPoint;

class UAAGlobalSecurityConfigurationTest {

	private UAAGlobalSecurityConfiguration configWithDiscovery(boolean enabled) {
		return configWithDiscovery(enabled, "/");
	}

	private UAAGlobalSecurityConfiguration configWithDiscovery(boolean enabled, String contextPath) {
		return configWithDiscovery(enabled, contextPath, null);
	}

	private UAAGlobalSecurityConfiguration configWithDiscovery(boolean enabled, String contextPath, List<String> paths) {
		return config(enabled, contextPath, paths, List.of(AuthenticationType.OAUTH2));
	}

	private UAAGlobalSecurityConfiguration config(boolean enabled, String contextPath, List<String> paths,
			List<AuthenticationType> types) {
		AuthenticationProperties properties = new AuthenticationProperties();
		properties.setTypes(types);
		Oauth2Properties oauth2 = new Oauth2Properties();
		properties.setOauth2(oauth2);
		oauth2.getOauthDiscovery().setEnabled(enabled);
		oauth2.getOauthDiscovery().setPaths(paths);
		properties.setContextPath(contextPath);

		UAAGlobalSecurityConfiguration config = new UAAGlobalSecurityConfiguration();
		config.authenticationProperties = properties; // protected field, same package
		return config;
	}

	@Test
	void usesPlainEntryPointWhenDiscoveryDisabled() {
		UAAGlobalSecurityConfiguration config = configWithDiscovery(false);
		// flag OFF must keep the pre-existing entry point verbatim
		Assertions.assertInstanceOf(UAALoginEntryPoint.class, config.resolveAuthenticationEntryPoint());
	}

	@Test
	void usesDiscoveryEntryPointWhenDiscoveryEnabled() {
		UAAGlobalSecurityConfiguration config = configWithDiscovery(true);
		// keeps UAALoginEntryPoint body and adds the resource_metadata challenge
		Assertions.assertInstanceOf(UAADiscoveryAuthenticationEntryPoint.class,
			config.resolveAuthenticationEntryPoint());
	}

	@Test
	void usesPathSelectiveEntryPointWhenPathsConfigured() {
		UAAGlobalSecurityConfiguration config = configWithDiscovery(true, "/", List.of("/mcp/**"));
		// scoping to selected paths swaps in the path-aware entry point
		Assertions.assertInstanceOf(PathSelectiveAuthenticationEntryPoint.class,
			config.resolveAuthenticationEntryPoint());
	}

	@Test
	void keepsWholeChainDiscoveryWhenPathsEmpty() {
		UAAGlobalSecurityConfiguration config = configWithDiscovery(true, "/", List.of());
		// empty paths behaves exactly like the global switch
		Assertions.assertInstanceOf(UAADiscoveryAuthenticationEntryPoint.class,
			config.resolveAuthenticationEntryPoint());
	}

	@Test
	void pathSelectiveChallengesDiscoveryOnlyOnConfiguredPaths() throws Exception {
		UAAGlobalSecurityConfiguration config = configWithDiscovery(true, "/", List.of("/mcp/**"));
		AuthenticationEntryPoint entryPoint = config.resolveAuthenticationEntryPoint();

		Assertions.assertTrue(commence(entryPoint, "/mcp/stream").getHeader(HttpHeaders.WWW_AUTHENTICATE)
			.contains("resource_metadata"));
		// a path outside the configured surface keeps the plain unauthorized response
		Assertions.assertNull(commence(entryPoint, "/api/companies").getHeader(HttpHeaders.WWW_AUTHENTICATE));
	}

	@Test
	void pathPatternsAreMatchedUnderTheContextPath() throws Exception {
		// patterns are written relative to the context path; a request carries the context path, so the
		// matcher must prepend it - otherwise discovery silently never matches under a non-root context path
		UAAGlobalSecurityConfiguration config = configWithDiscovery(true, "/api", List.of("/mcp/**"));
		AuthenticationEntryPoint entryPoint = config.resolveAuthenticationEntryPoint();

		Assertions.assertTrue(commence(entryPoint, "/api/mcp/stream").getHeader(HttpHeaders.WWW_AUTHENTICATE)
			.contains("resource_metadata"));
		// the bare pattern without the context path must not match
		Assertions.assertNull(commence(entryPoint, "/mcp/stream").getHeader(HttpHeaders.WWW_AUTHENTICATE));
		Assertions.assertNull(commence(entryPoint, "/api/companies").getHeader(HttpHeaders.WWW_AUTHENTICATE));
	}

	private MockHttpServletResponse commence(AuthenticationEntryPoint entryPoint, String uri) throws Exception {
		MockHttpServletRequest request = get(uri);
		MockHttpServletResponse response = new MockHttpServletResponse();
		entryPoint.commence(request, response, new BadCredentialsException("no token"));
		return response;
	}

	@Test
	void securesMetadataEndpointUnderNonRootContextPathWhenDiscoveryEnabled() {
		UAAGlobalSecurityConfiguration config = configWithDiscovery(true, "/api");
		// the metadata endpoint sits at the servlet root, so it must be secured on top of /api/**
		Assertions.assertTrue(config.resolveSecuredContexts()
			.contains(UAAGlobalSecurityConfiguration.PROTECTED_RESOURCE_METADATA_CONTEXT));
	}

	@Test
	void doesNotSecureMetadataEndpointWhenDiscoveryDisabled() {
		UAAGlobalSecurityConfiguration config = configWithDiscovery(false, "/api");
		Assertions.assertFalse(config.resolveSecuredContexts()
			.contains(UAAGlobalSecurityConfiguration.PROTECTED_RESOURCE_METADATA_CONTEXT));
	}

	@Test
	void doesNotSecureMetadataEndpointWhenOauth2NotAnAuthenticationType() {
		// the native metadata filter only exists for an OAUTH2 resource server, so without OAUTH2 the
		// endpoint must not be secured - securing a path no filter serves would just 401
		UAAGlobalSecurityConfiguration config = config(true, "/api", null, List.of(AuthenticationType.LOCAL));
		Assertions.assertFalse(config.resolveSecuredContexts()
			.contains(UAAGlobalSecurityConfiguration.PROTECTED_RESOURCE_METADATA_CONTEXT));
	}

	@Test
	void metadataPatternMatchesBareAndResourceSuffixedPaths() {
		// the pattern must match the plain endpoint (what clients fetch) and the resource-suffixed form,
		// and only those
		RequestMatcher matcher = PathPatternRequestMatcher.withDefaults()
			.matcher(UAAGlobalSecurityConfiguration.PROTECTED_RESOURCE_METADATA_CONTEXT);
		Assertions.assertTrue(matcher.matches(get("/.well-known/oauth-protected-resource")));
		Assertions.assertTrue(matcher.matches(get("/.well-known/oauth-protected-resource/tenant/one")));
		Assertions.assertFalse(matcher.matches(get("/api/companies")));
	}

	private MockHttpServletRequest get(String uri) {
		return new MockHttpServletRequest("GET", uri);
	}
}
