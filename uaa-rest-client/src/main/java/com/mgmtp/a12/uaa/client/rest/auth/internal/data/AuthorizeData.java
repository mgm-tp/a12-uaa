// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.data;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Store the response data from Token Renewal's REST API (/authorize).
 */
public class AuthorizeData {

	@JsonProperty("state")
	private String state;
	@JsonProperty("code")
	private String code;

	public AuthorizeData() {
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

}
