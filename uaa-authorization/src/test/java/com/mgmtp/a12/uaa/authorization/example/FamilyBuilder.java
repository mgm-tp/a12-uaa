// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.example;

import java.util.List;
import java.util.Map;

public final class FamilyBuilder {
	private String name;
	private String description;
	private Integer age;
	private List<String> addresses;
	private List<Address> addressObjects;
	private Map<String, Children> childrenAndAge;
	private Address primaryAddress;

	private FamilyBuilder() {
	}

	public static FamilyBuilder aFamily() {
		return new FamilyBuilder();
	}

	public FamilyBuilder withName(String name) {
		this.name = name;
		return this;
	}

	public FamilyBuilder withDescription(String description) {
		this.description = description;
		return this;
	}

	public FamilyBuilder withAge(Integer age) {
		this.age = age;
		return this;
	}

	public FamilyBuilder withAddresses(List<String> addresses) {
		this.addresses = addresses;
		return this;
	}

	public FamilyBuilder withAddressObjects(List<Address> addressObjects) {
		this.addressObjects = addressObjects;
		return this;
	}

	public FamilyBuilder withChildrenAndAge(Map<String, Children> childrenAndAge) {
		this.childrenAndAge = childrenAndAge;
		return this;
	}

	public FamilyBuilder withPrimaryAddress(Address primaryAddress) {
		this.primaryAddress = primaryAddress;
		return this;
	}

	public Family build() {
		Family family = new Family();
		family.setName(name);
		family.setDescription(description);
		family.setAge(age);
		family.setAddresses(addresses);
		family.setAddressObjects(addressObjects);
		family.setChildrenAndAge(childrenAndAge);
		family.setPrimaryAddress(primaryAddress);
		return family;
	}
}
