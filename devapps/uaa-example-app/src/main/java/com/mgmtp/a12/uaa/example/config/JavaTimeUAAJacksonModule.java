// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.config;

import com.mgmtp.a12.uaa.authentication.principal.UAAJacksonModule;

import tools.jackson.core.Version;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

public class JavaTimeUAAJacksonModule extends UAAJacksonModule {

	public JavaTimeUAAJacksonModule() {
		super(JavaTimeUAAJacksonModule.class.getName(), new Version(1, 0, 0, null, null, null));
	}

	@Override public void configurePolymorphicTypeValidator(BasicPolymorphicTypeValidator.Builder builder) {

	}

	@Override
	public void setupModule(SetupContext context) {
		super.setupModule(context);
	}
}