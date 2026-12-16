// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.config;

import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.principal.UAAJacksonModule;
import com.mgmtp.a12.uaa.example.principal.PrincipalMetadata;

import tools.jackson.core.Version;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Component
public class ExamplePrincipalJacksonModule extends UAAJacksonModule {

	public ExamplePrincipalJacksonModule() {
		super(ExamplePrincipalJacksonModule.class.getName(),
			new Version(1, 0, 0, null, null, null));
	}

	@Override
	public void configurePolymorphicTypeValidator(BasicPolymorphicTypeValidator.Builder builder) {
		builder.allowIfSubType(PrincipalMetadata.class);
	}
}