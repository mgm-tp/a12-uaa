// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security.internal;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.filter.GenericFilterBean;

import com.mgmtp.a12.uaa.authentication.filter.AbstractPathFilter;

public class DelegatingPathFilter extends AbstractPathFilter {

	private static final Logger LOGGER = LoggerFactory.getLogger(DelegatingPathFilter.class);

	private final GenericFilterBean delegatedFilter;

	public DelegatingPathFilter(String context, GenericFilterBean delegatedFilter) {
		super(PathPatternRequestMatcher.withDefaults().matcher(context));
		this.delegatedFilter = delegatedFilter;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		LOGGER.debug("Delegating to filter {} for path {}", delegatedFilter.getClass().getName(), request.getRequestURI());
		delegatedFilter.doFilter(request, response, filterChain);
	}

}
