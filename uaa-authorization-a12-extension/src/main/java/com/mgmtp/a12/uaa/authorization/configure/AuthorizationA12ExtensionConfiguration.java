// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.configure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mgmtp.a12.kernel.md.model.api.services.IDocumentModelResolver;
import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionRepository;
import com.mgmtp.a12.uaa.authorization.property.internal.ResourceConverter;
import com.mgmtp.a12.uaa.authorization.security.DataMasking;
import com.mgmtp.a12.uaa.authorization.security.ext.property.internal.DocumentUAADataMasking;
import com.mgmtp.a12.uaa.authorization.security.ext.property.internal.documentv2.DocumentV2FilterTargetAdapter;
import com.mgmtp.a12.uaa.authorization.security.ext.property.internal.documentv2.DocumentV2ResourceConverter;
import com.mgmtp.a12.uaa.authorization.security.spel.internal.UAAMethodSecurityExpressionHandler;

@Configuration
public class AuthorizationA12ExtensionConfiguration {

	@Bean
	public DataMasking createDataMaskingWithDocumentSupport(AuthorizationDefinitionRepository authorizationRepository,
		IDocumentModelResolver documentModelResolver) {
		return new DocumentUAADataMasking(authorizationRepository, documentModelResolver);
	}

	@Bean
	public ResourceConverter<?, ?> createDocumentV2ResourceConverter() {
		return new DocumentV2ResourceConverter();
	}

	@Bean
	public UAAMethodSecurityExpressionHandler.FilterTargetAdapter createFilterTargetAdapter() {
		return new DocumentV2FilterTargetAdapter();
	}

}
