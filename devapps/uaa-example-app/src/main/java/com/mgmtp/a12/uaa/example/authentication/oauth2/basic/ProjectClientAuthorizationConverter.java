// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.oauth2.basic;

import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientAuthenticationToken;
import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientConverter;

@Component
@Profile("!principal")
@ConditionalOnAuthentication(AuthenticationType.OAUTH2)
public class ProjectClientAuthorizationConverter implements UaaOauth2ClientConverter {

	@Inject
	BasicOauth2ClaimsExtractor basicOauth2ClaimsExtractor;

	@Autowired(required = false)
	private OAuth2AuthorizedClientService authorizedClientService;

	@Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}")
	private Optional<String> issuerUri;

	@Override public UaaOauth2ClientAuthenticationToken convert(OAuth2AuthenticationToken source) {
		JwtDecoder jwtDecoder = JwtDecoders.fromIssuerLocation(issuerUri.get());
		OAuth2AuthorizedClient oAuth2AuthorizedClient = authorizedClientService.loadAuthorizedClient(source.getAuthorizedClientRegistrationId(), "admin");
		Jwt decode = jwtDecoder.decode(oAuth2AuthorizedClient.getAccessToken().getTokenValue());
		UserDetails userDetails = basicOauth2ClaimsExtractor.extractClaims(decode);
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
