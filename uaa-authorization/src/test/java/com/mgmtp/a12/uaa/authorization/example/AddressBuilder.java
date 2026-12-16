// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.example;

public final class AddressBuilder {
	private Integer number;
	private String streetName;

	private AddressBuilder() {
	}

	public static AddressBuilder anAddress() {
		return new AddressBuilder();
	}

	public AddressBuilder withNumber(Integer number) {
		this.number = number;
		return this;
	}

	public AddressBuilder withStreetName(String streetName) {
		this.streetName = streetName;
		return this;
	}

	public Address build() {
		Address address = new Address();
		address.setNumber(number);
		address.setStreetName(streetName);
		return address;
	}
}
