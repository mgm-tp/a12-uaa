// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.introspection;

import java.util.HashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;

@ExtendWith(MockitoExtension.class)
public class EndpointIntrospectorTest {

	@Mock
	Environment environment;

	@Test
	public void testEndpointIntrospector_withEmptyEndpoints() {
		EndpointIntrospector introspector = new EndpointIntrospector(environment, new HashMap<>());
		introspector.process();
	}
}
