// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.setup;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

public class EnvironmentSetup implements EnvironmentPostProcessor {

	private static final String CONFIG_AUTHENTICATION_TYPE = "mgmtp.a12.uaa.authentication.types";

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		Map<String, Object> authTypes = new HashMap<>();
		authTypes.put(CONFIG_AUTHENTICATION_TYPE, getAuthenticationType(environment));
		environment.getPropertySources().addFirst(new MapPropertySource("authenticationTypes", authTypes));
	}

	private String getAuthenticationType(ConfigurableEnvironment environment) {
		Set<String> uniqueTypes = new LinkedHashSet<>();
		for (String profile : environment.getActiveProfiles()) {
			environment
				.getPropertySources()
				.stream()
				.filter(ps -> ps.getName().contains(profile))
				.map(ps -> (String) ps.getProperty(CONFIG_AUTHENTICATION_TYPE))
				.filter(Objects::nonNull)
				.findFirst()
				.ifPresent(value -> {
					for (String type : value.split(",")) {
						uniqueTypes.add(type.trim());
					}
				});
		}
		return String.join(",", uniqueTypes);
	}

}
