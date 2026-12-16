// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.oauth.internal;

import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;

import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientAuthenticationToken;
import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientConverter;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2ClaimsExtractor;

public class DefaultUaaOauth2ClientConverter implements UaaOauth2ClientConverter {

	@Inject
	private Oauth2ClaimsExtractor claimsExtractor;

	@Inject
	private Optional<OAuth2AuthorizedClientService> authorizedClientService;

	private String issuerUri;

	public DefaultUaaOauth2ClientConverter(String issuerUri) {
		this.issuerUri = issuerUri;
	}

	@Override
	public UaaOauth2ClientAuthenticationToken convert(OAuth2AuthenticationToken source) {
		return createUaaOauth2ClientAuthenticationToken(source, extractUserDetails(source));
	}

	private UaaOauth2ClientAuthenticationToken createUaaOauth2ClientAuthenticationToken(OAuth2AuthenticationToken source, UserDetails userDetails) {
		UaaOauth2ClientAuthenticationToken authenticationToken = new UaaOauth2ClientAuthenticationToken(userDetails,
			source.getAuthorities(), source.getAuthorizedClientRegistrationId(), source.getPrincipal());
		authenticationToken.setAuthenticated(true);
		authenticationToken.setDetails(source.getDetails());
		return authenticationToken;
	}

	private UserDetails extractUserDetails(OAuth2AuthenticationToken source) {
		String tokenValue = createOAuth2AuthorizedClient(source).getAccessToken().getTokenValue();
		return claimsExtractor.extractClaims(getJwtDecoder().decode(tokenValue));
	}

	JwtDecoder getJwtDecoder() {
		return JwtDecoders.fromIssuerLocation(issuerUri);
	}

	private OAuth2AuthorizedClient createOAuth2AuthorizedClient(OAuth2AuthenticationToken source) {
		return authorizedClientService.orElseThrow(IllegalStateException::new)
			.loadAuthorizedClient(source.getAuthorizedClientRegistrationId(), source.getPrincipal().getName());
	}
}
