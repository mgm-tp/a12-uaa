// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.certificate.internal;

import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.certificate.CertificateConverter;
import com.mgmtp.a12.uaa.authentication.certificate.CertificateValidator;
import com.mgmtp.a12.uaa.authentication.security.UAASecurityConfigurer;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAALoginEntryPoint;

@Configuration
@ConditionalOnAuthentication(AuthenticationType.CERTIFICATE)
public class CertificateSecurityConfigurer extends UAASecurityConfigurer<CertificateSecurityConfigurer> {

	@Inject
	private AuthenticationProperties authenticationProperties;
	@Inject
	private CertificateConverter certificatePrincipalCreator;
	@Inject
	private Optional<CertificateValidator> certificateValidator;

	@Override
	public void configure(HttpSecurity http) {
		UAALoginEntryPoint loginEntryPoint = new UAALoginEntryPoint(authenticationProperties.getUnauthorizedCode());
		CertificateAuthenticationFilter certificateAuthenticationFilter = new CertificateAuthenticationFilter(
			getAuthenticationManager(http), authenticationProperties.getContextPath(),
			authenticationProperties.getCertificateWhiteListAccessUrlPatterns(), loginEntryPoint);
		http.addFilterBefore(certificateAuthenticationFilter, AuthorizationFilter.class);
	}

	@Override
	protected Optional<AuthenticationProvider> createAuthenticationProvider() {
		return Optional.of(new CertificateAuthenticationProvider(certificatePrincipalCreator, certificateValidator));
	}
}
