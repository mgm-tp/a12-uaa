// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.service;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.example.entity.Company;
import com.mgmtp.a12.uaa.example.repository.CompanyRepository;

@Component
class CompanyPersister {

	@Inject
	private CompanyRepository companyRepository;

	@PreAuthorize("hasUAAPropertyPermission(#persistedComapny, #updatedComapny)")
	@Transactional
	public Company updateCompany(@SuppressWarnings("unused") Company persistedComapny, Company updatedComapny) {
		return companyRepository.save(updatedComapny);
	}

}
