// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.autoconfigure;

import jakarta.inject.Inject;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.jwt.Jwt;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.autoconfigure.Oauth2SecurityAutoConfiguration;
import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientConverter;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2ClaimsExtractor;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2GrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;
import com.mgmtp.a12.uaa.authentication.principal.autoconfigure.AuthenticationPrincipalExtensionProperties.Oauth2Config;
import com.mgmtp.a12.uaa.authentication.principal.oauth.internal.DefaultUaaOauth2ClientConverter;
import com.mgmtp.a12.uaa.authentication.principal.oauth.internal.JwtTokenPropertyExtractor;
import com.mgmtp.a12.uaa.authentication.principal.oauth.internal.UAAGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.principal.oauth.internal.UAAOauth2ClaimsExtractor;

@ConditionalOnAuthentication(AuthenticationType.OAUTH2)
@AutoConfigureBefore(Oauth2SecurityAutoConfiguration.class)
public class Oauth2UserAutoConfiguration {

	@Inject
	private AuthenticationPrincipalExtensionProperties authenticationUserProperties;
	@Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}")
	private String issuerUri;

	@Bean
	@ConditionalOnMissingBean(Oauth2GrantedAuthorityConverter.class)
	public Oauth2GrantedAuthorityConverter grantedAuthorityConverter() {
		Oauth2Config claimsConfig = authenticationUserProperties.getOauth2Config();
		return new UAAGrantedAuthorityConverter(claimsConfig.getRealmAccessMap(), claimsConfig.getRoles());
	}

	@Bean
	@ConditionalOnMissingBean(Oauth2ClaimsExtractor.class)
	public Oauth2ClaimsExtractor claimsExtractor() {
		Oauth2Config claimsConfig = authenticationUserProperties.getOauth2Config();
		return new UAAOauth2ClaimsExtractor(claimsConfig.getUserName());
	}

	@Bean
	UaaOauth2ClientConverter defaultUaaOauth2ClientConverter() {
		return new DefaultUaaOauth2ClientConverter(issuerUri);
	}

	@Bean
	public PropertyExtractor<Jwt> jwtUserPropertyExtractor() {
		return new JwtTokenPropertyExtractor();
	}

}
