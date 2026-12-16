// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.ssr.converter;

import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientAuthenticationToken;
import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientConverter;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2ClaimsExtractor;

@Component
public class SsrClientAuthorizationConverter implements UaaOauth2ClientConverter {

	@Inject
	Oauth2ClaimsExtractor ssrUserClaimsExtractor;

	@Autowired(required = false)
	private OAuth2AuthorizedClientService authorizedClientService;

	@Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}")
	private Optional<String> issuerUri;

	@Override public UaaOauth2ClientAuthenticationToken convert(OAuth2AuthenticationToken source) {
		JwtDecoder jwtDecoder = JwtDecoders.fromIssuerLocation(issuerUri.get());
		OAuth2AuthorizedClient oAuth2AuthorizedClient =
			authorizedClientService.loadAuthorizedClient(source.getAuthorizedClientRegistrationId(), source.getPrincipal().getName());
		Jwt decode = jwtDecoder.decode(oAuth2AuthorizedClient.getAccessToken().getTokenValue());
		UserDetails userDetails = ssrUserClaimsExtractor.extractClaims(decode);
		UaaOauth2ClientAuthenticationToken uaaOauth2ClientAuthenticationToken = new UaaOauth2ClientAuthenticationToken(
			userDetails,
			source.getAuthorities(),
			source.getAuthorizedClientRegistrationId(),
			source.getPrincipal()
		);
		uaaOauth2ClientAuthenticationToken.setAuthenticated(true);
		uaaOauth2ClientAuthenticationToken.setDetails(source.getDetails());
		return uaaOauth2ClientAuthenticationToken;
	}
}
