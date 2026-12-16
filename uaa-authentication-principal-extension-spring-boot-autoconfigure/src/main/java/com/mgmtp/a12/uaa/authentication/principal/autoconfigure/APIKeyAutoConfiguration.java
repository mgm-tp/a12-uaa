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
import com.mgmtp.a12.uaa.authentication.apikey.APIKeyConverter;
import com.mgmtp.a12.uaa.authentication.autoconfigure.AuthenticationAutoConfiguration;
import com.mgmtp.a12.uaa.authentication.principal.apikey.internal.APIKeyPrincipalConverter;

@ConditionalOnAuthentication(AuthenticationType.API_KEY)
@AutoConfigureBefore(AuthenticationAutoConfiguration.class)
public class APIKeyAutoConfiguration {

	@Inject
	private AuthenticationPrincipalExtensionProperties authenticationUserProperties;

	@Bean
	@ConditionalOnMissingBean(APIKeyConverter.class)
	public APIKeyConverter uaaAPIKeyConverter() {
		return new APIKeyPrincipalConverter(authenticationUserProperties.getApiKeyConfig().getUsernameField(),
			authenticationUserProperties.getApiKeyConfig().getUserRoleField());
	}

}
