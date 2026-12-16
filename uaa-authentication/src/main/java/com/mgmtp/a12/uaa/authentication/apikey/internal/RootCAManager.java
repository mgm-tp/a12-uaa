// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.apikey.internal;

import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;

public class RootCAManager {
	private static final Logger LOGGER = LoggerFactory.getLogger(RootCAManager.class);

	private List<Resource> rootCAResources;

	private static List<X509Certificate> rootCAs = new ArrayList<>();

	public RootCAManager(List<Resource> rootCAResources) {
		this.rootCAResources = rootCAResources;
	}

	@PostConstruct
	public void init() {
		rootCAs = rootCAResources.stream()
			.map(APIKeyUtils::getX509Certificate)
			.filter(Objects::nonNull)
			.collect(Collectors.toList());
		LOGGER.info("Loaded [{}] rootCAs.", rootCAs.stream().count());
	}

	public List<X509Certificate> getRootCAs() {
		return rootCAs;
	}
}
