// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest;

import com.mgmtp.a12.connector.rest.RestGetConnector;
import com.mgmtp.a12.connector.rest.RestPostConnector;
import com.mgmtp.a12.connector.rest.RestServerRequest;
import com.mgmtp.a12.connector.rest.UrlBuilderSupport;

public class AuthenticationRestClient {

	private static final String CONTEXT = "uaa-authentication";
	private static final String ENDPOINT_TOKEN_VALID = "tokenValid";
	private static final String ENDPOINT_CURRENT_USER = "currentUser";
	private static final String[] ENDPOINT_LOGOUT = { "user", "logout" };

	private RestGetConnector getConnector;
	private RestPostConnector postConnector;
	private UrlBuilderSupport urlBuilderSupport;
	private UrlBuilderSupport logoutBuilderSupport;

	public AuthenticationRestClient(String baseUrl, RestGetConnector getConnector, RestPostConnector postConnector) {
		this.getConnector = getConnector;
		this.postConnector = postConnector;
		this.urlBuilderSupport = UrlBuilderSupport.withBaseUrl(baseUrl, CONTEXT);
		this.logoutBuilderSupport = UrlBuilderSupport.withBaseUrl(baseUrl, ENDPOINT_LOGOUT);
	}

	/**
	 * Convenience method for getting current user with UAA base type.
	 * @return CurrentUser
	 */
	public CurrentUser currentUser() {
		return currentUser(CurrentUser.class);
	}

	/**
	 * Load current user with custom return type.
	 * @param userType user type
	 * @return CurrentUser
	 * @param <T> Generic type
	 */
	public <T extends CurrentUser> T currentUser(Class<T> userType) {
		String url = urlBuilderSupport.createBuilder().pathSegment(ENDPOINT_CURRENT_USER).toUriString();
		return getConnector.callServer(url, RestServerRequest.empty(), userType).getData();
	}

	public boolean tokenValid(String token) {
		String url = urlBuilderSupport.createBuilder().pathSegment(ENDPOINT_TOKEN_VALID).toUriString();
		try {
			RestServerRequest<String> tokenRequest = RestServerRequest.withPayload(token);
			return postConnector.callServer(url, tokenRequest, Boolean.class).getData();
		} catch (Exception e) {
			//nothing
		}
		return false;
	}

	public void logout() {
		String url = logoutBuilderSupport.createBuilder().toUriString();
		getConnector.callServer(url, RestServerRequest.empty(), Void.class);
	}

}
