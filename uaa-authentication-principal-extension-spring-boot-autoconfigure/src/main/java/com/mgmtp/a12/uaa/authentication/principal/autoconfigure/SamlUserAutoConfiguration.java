// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.autoconfigure;

import jakarta.inject.Inject;

import org.opensaml.saml.saml2.core.Response;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.autoconfigure.AuthenticationAutoConfiguration;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;
import com.mgmtp.a12.uaa.authentication.principal.saml.internal.AssertionTokenPropertyExtractor;
import com.mgmtp.a12.uaa.authentication.principal.saml.internal.UAASamlAssertionExtractor;
import com.mgmtp.a12.uaa.authentication.principal.saml.internal.UAASamlGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.saml.SamlAssertionExtractor;
import com.mgmtp.a12.uaa.authentication.saml.SamlGrantedAuthorityConverter;

@ConditionalOnAuthentication(AuthenticationType.SAML)
@AutoConfigureBefore(AuthenticationAutoConfiguration.class)
public class SamlUserAutoConfiguration {

	@Inject
	private AuthenticationPrincipalExtensionProperties authenticationUserProperties;

	/**
	 * Default implementation if project doesn't bring it's own.
	 */
	@Bean
	@ConditionalOnMissingBean(SamlAssertionExtractor.class)
	public SamlAssertionExtractor samlAssertionExtractor() {
		return new UAASamlAssertionExtractor(authenticationUserProperties.getSamlConfig().getAssertionUserProperty());
	}

	@Bean
	@ConditionalOnMissingBean(SamlGrantedAuthorityConverter.class)
	public SamlGrantedAuthorityConverter samlGrantedAuthorityConverter() {
		return new UAASamlGrantedAuthorityConverter();
	}

	@Bean
	public PropertyExtractor<Response> assertionUserPropertyExtractor() {
		return new AssertionTokenPropertyExtractor();
	}

}
