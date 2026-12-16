// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;


//@Entity
//@FilterDef(
//	name = "filterByCountry",
//	parameters = @ParamDef(name = "country_code", type = "string"))
//@Filters({
//	@Filter(name = "filterByCountry", condition = "country_code = :country_code")
//})
public class Company implements Serializable {

//	@Id
//	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
//	@Column(nullable = false)
	private String owner;
	private String name;
//	@Column(nullable = false)
	private String countryCode;
//	@Column(nullable = false, unique = true)
	private String taxNumber;
//	@OneToMany(cascade = CascadeType.ALL)
//	@JoinColumn(name = "company_id")
	private List<Employee> employees = new LinkedList<>();

	public Company() {
		super();
	}

	public Company(String name) {
		super();
		this.name = name;
	}

	public String getOwner() {
		return owner;
	}

	public void setOwner(String owner) {
		this.owner = owner;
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

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getTaxNumber() {
		return taxNumber;
	}

	public void setTaxNumber(String taxNumber) {
		this.taxNumber = taxNumber;
	}

	public List<Employee> getEmployees() {
		return employees;
	}

	public void setEmployees(List<Employee> employees) {
		this.employees = employees;
	}

	public void addEmplyee(Employee emplyee) {
		employees.add(emplyee);
	}

	@Override
	public String toString() {
		final StringBuilder builder = new StringBuilder();
		builder.append("Company [id=").append(id).append(", owner=").append(owner).append(", name=").append(name).append(", countryCode=")
			.append(countryCode).append(", taxNumber=")
			.append(taxNumber).append("]");
		return builder.toString();
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (prime * result) + ((id == null) ? 0 : id.hashCode());
		result = (prime * result) + ((name == null) ? 0 : name.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final Company other = (Company) obj;
		if (id == null) {
			if (other.id != null) {
				return false;
			}
		} else if (!id.equals(other.id)) {
			return false;
		}
		if (name == null) {
			return other.name == null;
		} else
			return name.equals(other.name);
	}

}
