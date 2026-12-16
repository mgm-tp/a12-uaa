// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest;

import org.springframework.http.HttpStatus;

public class UAARestClientException extends RuntimeException {

	private HttpStatus status;

	public UAARestClientException(HttpStatus status, String statusText) {
		super(statusText);
		this.status = status;
	}

	public HttpStatus getStatus() {
		return status;
	}

}
