// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.locator;

import java.net.HttpCookie;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.internal.CookieSupport;
import com.mgmtp.a12.uaa.client.rest.auth.internal.RequestKeys;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;

public class AbstractHttpAuthorizationDataLocator {

	public AbstractHttpAuthorizationDataLocator() {
		super();
	}

	protected AuthorizationData convertData(List<HttpCookie> cookies, String authenticationToken, String tokenRenewInSeconds, String url,
		TokenType tokenType) {

		String sessionId = CookieSupport.findCookie(cookies, RequestKeys.SESSION_KEY).map(HttpCookie::getValue).orElse(null);

		if (StringUtils.isBlank(authenticationToken)) {
			throw new RuntimeException(
				"Unable convert credentials. Is your credentials valid ? - missing auth token in page %s".formatted(url));
		}
		Integer tokenRenewInstant = null;
		if (StringUtils.isNotEmpty(tokenRenewInSeconds)) {
			tokenRenewInstant = (Integer.parseInt(tokenRenewInSeconds));
		}
		return new AuthorizationData(authenticationToken, tokenType, sessionId, tokenRenewInstant);
	}

}