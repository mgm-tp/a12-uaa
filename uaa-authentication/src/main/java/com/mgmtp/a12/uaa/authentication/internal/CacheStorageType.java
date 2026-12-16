// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

public final class CacheStorageType {

	private CacheStorageType(){
	}

	public static final String JWT_TOKEN = "tokenCache";
	// Saml caches
	public static final String SAML_JWT_TOKEN = "samlJwtTokenCache";
	public static final String SAML_LOGOUT_REQUEST = "samlLogoutRequestCache";
	public static final String SAML_AUTHENTICATION_REQUEST = "samlAuthenticationRequestCache";
	public static final String SAML_AUTHORIZATION_CODE = "authorizationCodeCache";

	// token exchange caches
	public static final String EXCHANGE_CODE_CHALLENGE = "codeChallengeCache";
	public static final String EXCHANGE_CODE = "codeCache";
	public static final String EXCHANGE_TOKEN_HINT = "tokenHintCache";

	public static final String YAML_ROLE_MAPPING = "roleMapping";

	// PAT caches
	public static final String PAT_TOKEN = "patTokenCache";
}
