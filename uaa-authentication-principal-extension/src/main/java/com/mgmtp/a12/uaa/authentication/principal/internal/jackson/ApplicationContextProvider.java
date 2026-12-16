// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal.jackson;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.principal.PrincipalFactory;

@Component
class ApplicationContextProvider {

	private static PrincipalFactory principalFactory;
	@Inject
	private ApplicationContext applicationContext;

	@PostConstruct
	void initialize() {
		principalFactory = applicationContext.getBean(PrincipalFactory.class);
	}

	public static PrincipalFactory getPrincipalFactory() {
		return principalFactory;
	}

}
