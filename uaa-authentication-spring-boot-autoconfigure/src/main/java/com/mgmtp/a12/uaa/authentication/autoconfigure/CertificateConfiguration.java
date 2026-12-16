// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.autoconfigure;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;

public class CertificateConfiguration implements EnvironmentPostProcessor {
	private static final String CONFIG_AUTHENTICATION_TYPE = "mgmtp.a12.uaa.authentication.types";
	private static final String CONFIG_SSL_ENABLED = "server.ssl.enabled";
	private static final String SSL_PROPERTIES = "sslProperties";

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		String authTypes = environment.getProperty(CONFIG_AUTHENTICATION_TYPE);
		if (authTypes == null || authTypes.isEmpty()) {
			return;
		}
		String[] listAuthTypes = authTypes.split(",");
		if (Arrays.asList(listAuthTypes).contains(AuthenticationType.CERTIFICATE.name())) {
			Map<String, Object> sslProps = new HashMap<>();
			sslProps.put(CONFIG_SSL_ENABLED, true);
			environment.getPropertySources().addFirst(new MapPropertySource(SSL_PROPERTIES, sslProps));
		}
	}
}
