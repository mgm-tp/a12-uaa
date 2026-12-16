// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.integration.documentation;

import java.util.LinkedList;
import java.util.List;

public class Company {
	private Long id;
	private String name;
	private String taxNumber;
	private Country country;
	private List<Country> offices = new LinkedList<>();

	public Company(Long id, String name, String taxNumber, Country country) {
		this.id = id;
		this.name = name;
		this.taxNumber = taxNumber;
		this.country = country;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getTaxNumber() {
		return taxNumber;
	}

	public void setTaxNumber(String taxNumber) {
		this.taxNumber = taxNumber;
	}

	public Country getCountry() {
		return country;
	}

	public List<Country> getOffices() {
		return offices;
	}

	public Company addOffice(Country office) {
		offices.add(office);
		return this;
	}

	@Override
	public String toString() {
		return "Company [id=" + id + ", name=" + name + ", taxNumber=" + taxNumber + ", country=" + country + "]";
	}

}