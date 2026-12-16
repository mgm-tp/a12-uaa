// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.controller;

import java.util.List;

import jakarta.inject.Inject;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.mgmtp.a12.uaa.example.entity.Company;
import com.mgmtp.a12.uaa.example.service.CompanyService;

@RestController
public class CompanyController {

	@Inject
	private CompanyService companyService;

	@PreAuthorize("hasUAAPermission('Load company')")
	@GetMapping("/loadAllCompanies")
	@ResponseBody
	public List<Company> loadAllCompanies() {
		return companyService.loadAllCompanies();
	}

	@PreAuthorize("hasUAAPermission('Company save')")
	@PostMapping("/saveCompany")
	@ResponseBody
	public String saveCompany(@RequestBody Company company) {
		companyService.saveCompany(company);
		return "CREATED";
	}

	@PreAuthorize("hasUAAPermission('Company update')")
	@PostMapping("/updateCompany")
	@ResponseBody
	public String updateCompany(@RequestBody Company company) {
		companyService.updateCompanyFromExternalSource(company);
		return "UPDATED";
	}
}
