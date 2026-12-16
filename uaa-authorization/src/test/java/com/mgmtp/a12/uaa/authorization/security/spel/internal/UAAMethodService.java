// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;

import com.mgmtp.a12.uaa.authorization.DecisionContext;
import com.mgmtp.a12.uaa.authorization.model.Company;

public class UAAMethodService {

	@PreAuthorize("hasUAAPermission('load company')")
	public Object hasUAAPermission() {
		return null;
	}

	@PreAuthorize("generateRepositoryPermissions('load company')")
	public Object generateRepositoryPermissions() {
		return null;
	}

	@PostAuthorize("hasUAAPropertyPermission(#company)")
	public Object hasUAAPropertyPermissionReadMode(@DecisionContext("resource") Company company) {
		return null;
	}

	@PostAuthorize("hasUAAPropertyPermission(#company1, #company2)")
	public Object hasUAAPropertyPermissionWriteMode(Company company1, Company company2) {
		return null;
	}
}
