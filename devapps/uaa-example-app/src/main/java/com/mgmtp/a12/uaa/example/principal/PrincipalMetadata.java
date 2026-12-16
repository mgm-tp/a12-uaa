// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.principal;

import java.io.Serializable;

import com.mgmtp.a12.uaa.authentication.principal.UAAJsonSerialization;

@UAAJsonSerialization
public class PrincipalMetadata implements Serializable {

	private String nationality;

	public PrincipalMetadata() {
		super();
	}

	public PrincipalMetadata(String nationality) {
		super();
		this.nationality = nationality;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	@Override
	public String toString() {
		return "Metadata [nationality=" + nationality + "]";
	}

}
