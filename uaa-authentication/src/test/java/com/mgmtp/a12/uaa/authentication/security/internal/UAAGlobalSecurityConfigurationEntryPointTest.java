/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.authentication.security.internal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Oauth2Properties;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAADiscoveryAuthenticationEntryPoint;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAALoginEntryPoint;

class UAAGlobalSecurityConfigurationEntryPointTest {

	private UAAGlobalSecurityConfiguration configWithDiscovery(boolean enabled) {
		AuthenticationProperties properties = new AuthenticationProperties();
		Oauth2Properties oauth2 = new Oauth2Properties();
		properties.setOauth2(oauth2);
		oauth2.getOauthDiscovery().setEnabled(enabled);

		UAAGlobalSecurityConfiguration config = new UAAGlobalSecurityConfiguration();
		config.authenticationProperties = properties; // protected field, same package
		return config;
	}

	@Test
	void usesPlainEntryPointWhenDiscoveryDisabled() {
		UAAGlobalSecurityConfiguration config = configWithDiscovery(false);
		// flag OFF must keep the pre-existing entry point verbatim
		Assertions.assertInstanceOf(UAALoginEntryPoint.class, config.resolveAuthenticationEntryPoint());
	}

	@Test
	void usesDiscoveryEntryPointWhenDiscoveryEnabled() {
		UAAGlobalSecurityConfiguration config = configWithDiscovery(true);
		// keeps UAALoginEntryPoint body and adds the resource_metadata challenge
		Assertions.assertInstanceOf(UAADiscoveryAuthenticationEntryPoint.class,
			config.resolveAuthenticationEntryPoint());
	}
}
