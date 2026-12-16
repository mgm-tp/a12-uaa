// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.autoconfigure;

import java.util.Optional;

import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.autoconfigure.AuthenticationAutoConfiguration;
import com.mgmtp.a12.uaa.authentication.pat.PatConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;
import com.mgmtp.a12.uaa.authentication.principal.pat.internal.PatPrincipalConverter;

@ConditionalOnAuthentication(AuthenticationType.PERSONAL_ACCESS_TOKEN)
@AutoConfigureBefore(AuthenticationAutoConfiguration.class)
public class PatAutoConfiguration {

	/**
	 * The default {@link PatConverter}, suppressed by a converter the application declares.
	 * <p>
	 * Declared with the concrete return type on purpose: conditions match on the declared type of a bean definition, and
	 * that is how another UAA artifact tells this default apart from a converter the project itself defined.
	 */
	@Bean
	@ConditionalOnMissingBean(PatConverter.class)
	public PatPrincipalConverter patConverter(PrincipalProcessor principalProcessor,
			Optional<PatGrantedAuthorityConverter> authorityConverter) {
		return new PatPrincipalConverter(principalProcessor, authorityConverter);
	}
}
