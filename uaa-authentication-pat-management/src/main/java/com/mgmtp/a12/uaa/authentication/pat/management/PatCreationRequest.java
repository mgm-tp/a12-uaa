// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management;

/**
 * Request payload for creating a personal access token. The lifetime is requested as a number of days; the absolute
 * expiry is computed server side.
 */
public class PatCreationRequest {

	private String name;

	private Integer expiresInDays;

	public PatCreationRequest() {
	}

	public PatCreationRequest(String name, Integer expiresInDays) {
		this.name = name;
		this.expiresInDays = expiresInDays;
	}

	/**
	 * @return human readable label chosen by the user, used to recognize the token in the token list
	 */
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	/**
	 * @return the requested lifetime in days, or {@code null} for a non-expiring token
	 */
	public Integer getExpiresInDays() {
		return expiresInDays;
	}

	public void setExpiresInDays(Integer expiresInDays) {
		this.expiresInDays = expiresInDays;
	}

	/**
	 * @return {@code true} when no lifetime was requested
	 */
	public boolean isNonExpiring() {
		return expiresInDays == null;
	}
}
