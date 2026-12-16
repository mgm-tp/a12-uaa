// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.locator;

import java.net.HttpCookie;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.internal.CookieSupport;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;

public class RequestAuthorizationDataLocator extends AbstractHttpAuthorizationDataLocator implements AuthorizationDataLocator<HttpServletRequest> {

	private String authorizationHeaderName;

	public RequestAuthorizationDataLocator(String authorizationHeaderName) {
		this.authorizationHeaderName = authorizationHeaderName;
	}

	@Override
	public AuthorizationData convert(HttpServletRequest request) {
		if (StringUtils.isBlank(authorizationHeaderName) || StringUtils.isBlank(request.getHeader(authorizationHeaderName))) {
			return null;
		}
		List<HttpCookie> cookies = CookieSupport.convert(extractCookies(request));
		String authenticationToken = request.getHeader(authorizationHeaderName);
		AuthorizationData authorizationData = convertData(cookies, authenticationToken, null, request.getRequestURL().toString(), TokenType.DELEGATED);
		//in delegated mode we can;t have userID calculated with each req. This would make caching useless 
		authorizationData.setUniqueUserIdentification(null);
		return authorizationData;
	}

	private List<String> extractCookies(HttpServletRequest request) {
		String cookie = request.getHeader(HttpHeaders.COOKIE);
		if (StringUtils.isNotBlank(cookie)) {
			String[] cookies = StringUtils.split(cookie, ";");
			return Arrays.asList(cookies);
		}
		return Collections.emptyList();
	}
}
