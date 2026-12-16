// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.autoconfigure;

import jakarta.inject.Inject;

import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.autoconfigure.AuthenticationAutoConfiguration;
import com.mgmtp.a12.uaa.authentication.certificate.CertificateConverter;
import com.mgmtp.a12.uaa.authentication.principal.certificate.internal.CertificatePrincipalConverter;

@ConditionalOnAuthentication(AuthenticationType.CERTIFICATE)
@AutoConfigureBefore(AuthenticationAutoConfiguration.class)
public class CertificateAutoConfiguration {

	@Inject
	private AuthenticationPrincipalExtensionProperties authenticationUserProperties;

	@Bean
	@ConditionalOnMissingBean(CertificateConverter.class)
	public CertificateConverter uaaCertificateConverter() {
		return new CertificatePrincipalConverter(authenticationUserProperties.getCertificateConfig().getUsernameField(),
			authenticationUserProperties.getCertificateConfig().getUserRoleField());
	}

}
