// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest;

import com.mgmtp.a12.connector.rest.RestGetConnector;
import com.mgmtp.a12.connector.rest.RestServerRequest;
import com.mgmtp.a12.connector.rest.UrlBuilderSupport;

public class AuthorizationRestClient {

	private static String[] URL = { "uaa-authorization", "reloadRules" };

	private RestGetConnector getConnector;
	private UrlBuilderSupport urlBuilderSupport;

	public AuthorizationRestClient(String baseUrl, RestGetConnector getConnector) {
		this.getConnector = getConnector;
		this.urlBuilderSupport = UrlBuilderSupport.withBaseUrl(baseUrl, URL);
	}

	public String reloadRules() {
		String url = urlBuilderSupport.createBuilder().toUriString();
		return getConnector.callServer(url, RestServerRequest.empty(), String.class).getData();
	}

}
