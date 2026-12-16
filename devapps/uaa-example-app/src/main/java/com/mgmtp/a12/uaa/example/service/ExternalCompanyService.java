// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import com.mgmtp.a12.uaa.example.dto.CompanyDataExt;
import com.mgmtp.a12.uaa.example.dto.CompanyDataLoaderContext;
import com.mgmtp.a12.uaa.example.entity.Company;

@Service
public class ExternalCompanyService {

	@PreAuthorize("hasUAAPermission('Access external company')")
	public CompanyDataExt loadExternalCountryData(@P("companyDataLoaderContext") CompanyDataLoaderContext ctx, Company company) {
		//simulate load company data
		CompanyDataExt companyDataExt = new CompanyDataExt();
		companyDataExt.setName(company.getName());
		companyDataExt.setTaxNumber(company.getTaxNumber());
		companyDataExt.setCountryCode(company.getCountryCode());

		return companyDataExt;
	}
}
