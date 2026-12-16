// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth.internal.client;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientAuthenticationToken;
import com.mgmtp.a12.uaa.authentication.oauth.client.internal.ReverseLogoutOauth2AuthenticationTokenFilter;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator;

public class ReverseLogoutOauth2AuthenticationTokenFilterTest {

	private static String ACCESS_TOKEN = "eylyIn0..BDVU_ACnmNOyoHIc.DOBaIA.dq4hhRzgdiQ";

	@Test
	public void checkResetToOriginalOauth2TokenBeforeLogoutSupport() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/logout");

		MockHttpServletResponse response = new MockHttpServletResponse();

		ReverseLogoutOauth2AuthenticationTokenFilter filter =
			new ReverseLogoutOauth2AuthenticationTokenFilter();

		Assertions.assertTrue(
			PathPatternRequestMatcher.withDefaults()
				.matcher(org.springframework.http.HttpMethod.GET, "/logout")
				.matches(request)
		);

		SecurityContextHolder.getContext().setAuthentication(createUAAOauth2ClientAuthenticationToken());
		Assertions.assertEquals(UaaOauth2ClientAuthenticationToken.class,
			SecurityContextHolder.getContext().getAuthentication().getClass());

		filter.doFilter(request, response, new MockFilterChain());

		Assertions.assertEquals(OAuth2AuthenticationToken.class,
			SecurityContextHolder.getContext().getAuthentication().getClass());
	}

	private UaaOauth2ClientAuthenticationToken createUAAOauth2ClientAuthenticationToken() {

		Map<String, Object> claims = new HashMap<>();
		claims.put("groups", "ROLE_USER");
		claims.put("sub", "12345");
		OidcIdToken idToken = new OidcIdToken(ACCESS_TOKEN, Instant.now(),
			Instant.now().plusSeconds(60), claims);

		Collection<GrantedAuthority> authorities = new ArrayList<>();
		authorities.add(new SimpleGrantedAuthority("USER"));
		OidcUser user = new DefaultOidcUser(authorities, idToken);

		UserDetails userDetails = UserDataCreator.createUser("admin", "admin");
		UaaOauth2ClientAuthenticationToken uaaOauth2ClientAuthenticationToken = new UaaOauth2ClientAuthenticationToken(
			userDetails,
			userDetails.getAuthorities(),
			"oidc",
			user);
		uaaOauth2ClientAuthenticationToken.setAuthenticated(true);
		uaaOauth2ClientAuthenticationToken.setDetails(null);
		return uaaOauth2ClientAuthenticationToken;
	}

}
