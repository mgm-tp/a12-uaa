// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.service;

import java.util.List;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mgmtp.a12.uaa.example.dto.CompanyDataExt;
import com.mgmtp.a12.uaa.example.dto.CompanyDataLoaderContext;
import com.mgmtp.a12.uaa.example.entity.Company;
import com.mgmtp.a12.uaa.example.repository.CompanyRepository;

@Service
public class CompanyService {

	private static final Logger LOGGER = LoggerFactory.getLogger(CompanyService.class);

	@Inject
	private CompanyRepository companyRepository;

	@Inject
	private ExternalCompanyService externalCompanyService;
	@Inject
	private CompanyPersister companyPersister;

	@PostFilter("hasUAAPropertyPermission(filterObject)")
	public List<Company> loadAllCompanies() {
		return companyRepository.findAll();
	}

	@PostAuthorize("hasUAAPropertyPermission(null, returnObject)")
	public Company saveCompany(Company company) {
		return company;
	}

	/**
	 * This method used to simulate the #resource
	 * authorization json file line 133 and 147
	 * @param company
	 */
	public void updateCompanyFromExternalSource(Company company) {
		Company currentCompany;
		if (company.getId() == null) {
			currentCompany = companyRepository.findByName(company.getName());
		} else {
			currentCompany = companyRepository.findById(company.getId()).get();
		}

		if (currentCompany == null) {
			LOGGER.info("Can not find any company following id: [] or name: []", company.getId(), company.getName());
			return;
		}

		CompanyDataLoaderContext dataLoaderContext = new CompanyDataLoaderContext();
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		dataLoaderContext.setUserName(authentication.getName());
		dataLoaderContext.setCountryCode(company.getCountryCode());

		CompanyDataExt externalCountryData = externalCompanyService.loadExternalCountryData(dataLoaderContext, company);
		company.setName(externalCountryData.getName());
		company.setTaxNumber(externalCountryData.getTaxNumber());
		company.setCountryCode(externalCountryData.getCountryCode());
		company.setId(currentCompany.getId());

		companyPersister.updateCompany(currentCompany, company);
	}
}
