// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.example;

import java.util.List;
import java.util.Map;

import org.javers.core.metamodel.annotation.Id;

public class Family {
	@Id
	private String name;
	private String description;
	private Integer age;
	private List<String> addresses;
	private List<Address> addressObjects;
	private Map<String, Children> childrenAndAge;
	private Address primaryAddress;

	public List<Address> getAddressObjects() {
		return addressObjects;
	}

	public void setAddressObjects(List<Address> addressObjects) {
		this.addressObjects = addressObjects;
	}

	public Address getPrimaryAddress() {
		return primaryAddress;
	}

	public void setPrimaryAddress(Address primaryAddress) {
		this.primaryAddress = primaryAddress;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Map<String, Children> getChildrenAndAge() {
		return childrenAndAge;
	}

	public void setChildrenAndAge(Map<String, Children> childrenAndAge) {
		this.childrenAndAge = childrenAndAge;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Integer getAge() {
		return age;
	}

	public void setAge(Integer age) {
		this.age = age;
	}

	public List<String> getAddresses() {
		return addresses;
	}

	public void setAddresses(List<String> addresses) {
		this.addresses = addresses;
	}

	@Override
	public String toString() {
		return "Family [name=" + name + ", description=" + description + ", age=" + age + ", addresses=" + addresses + ", addressObjects=" + addressObjects
			+ ", childrenAndAge=" + childrenAndAge + ", primaryAddress=" + primaryAddress + "]";
	}

}
