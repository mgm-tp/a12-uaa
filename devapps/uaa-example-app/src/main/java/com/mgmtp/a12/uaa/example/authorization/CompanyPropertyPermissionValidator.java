// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authorization;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authorization.property.JavaPropertyRight;
import com.mgmtp.a12.uaa.example.entity.Company;
import com.mgmtp.a12.uaa.example.principal.extension.ExtendedPrincipal;

@Component
public class CompanyPropertyPermissionValidator implements JavaPropertyRight<Company, ExtendedPrincipal> {

	private static final Logger LOGGER = LoggerFactory.getLogger(CompanyPropertyPermissionValidator.class);

	@Override
	public Company maskData(Company resource, ExtendedPrincipal principal) {
		LOGGER.info("Checking property permission on read.");
		return resource;
	}

	@Override
	public boolean checkPropertyChanges(Company persistedResource, Company updatedResource, ExtendedPrincipal principal) {
		LOGGER.info("Checking property permission on write.");
		return true;
	}
}
