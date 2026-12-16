// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security;

import org.springframework.web.filter.GenericFilterBean;

public class FilterRegistration {

	private String context;

	private GenericFilterBean filter;

	public FilterRegistration(String context, GenericFilterBean filter) {
		this.context = context;
		this.filter = filter;
	}

	public String getContext() {
		return context;
	}

	public void setContext(String context) {
		this.context = context;
	}

	public GenericFilterBean getFilter() {
		return filter;
	}

	public void setFilter(GenericFilterBean filter) {
		this.filter = filter;
	}

}
