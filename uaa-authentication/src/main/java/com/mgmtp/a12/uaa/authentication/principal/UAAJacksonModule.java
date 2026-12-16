// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import org.springframework.security.jackson.SecurityJacksonModule;

import tools.jackson.core.Version;

public abstract class UAAJacksonModule extends SecurityJacksonModule {

	public UAAJacksonModule(String name, Version version) {
		super(name, version);
	}

}
