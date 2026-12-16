// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal;

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.apache.commons.lang3.StringUtils;

import com.mgmtp.a12.uaa.client.rest.config.properties.OidcProperties;

public class URLUtils {

	private static final String SLASH_SYMBOL = "/";
	private static final String BASE_URL = "%s/realms/%s/protocol/openid-connect";

	public static String getIdpBaseUrl(OidcProperties.BaseOauth2ClientTypeProperties oauth2Properties) {
		String idpBaseUrl = StringUtils.removeEnd(oauth2Properties.getIdpBase().getUrl(), SLASH_SYMBOL);
		return BASE_URL.formatted(idpBaseUrl, oauth2Properties.getRealmName());
	}

	public static String getFullUrl(String baseUrl, String relativeUrl) {
		baseUrl = StringUtils.removeEnd(baseUrl, SLASH_SYMBOL);
		relativeUrl = StringUtils.removeStart(relativeUrl, SLASH_SYMBOL);
		return "%s%s%s".formatted(baseUrl, SLASH_SYMBOL, relativeUrl);
	}

	public static String urlEncode(String data) throws MalformedURLException {
		try {
			return URLEncoder.encode(data, StandardCharsets.UTF_8.name());
		} catch (UnsupportedEncodingException e) {
			throw new MalformedURLException("Unsupported encoding UTF-8");
		}
	}

}
