// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.web.internal;

import jakarta.inject.Inject;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;

@RestController
@ResponseBody
@ConditionalOnAuthentication(AuthenticationType.OAUTH2)
@RequestMapping("#{T(org.apache.commons.lang3.StringUtils).removeEnd('${mgmtp.a12.uaa.authentication.context-path:/}', '/')}/uaa-authentication")
public class Oauth2TokenHandlingController {

	@Inject
	private JwtDecoder jwtDecoder;

	@PostMapping(value = "oauth2TokenValid", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Boolean> isOauth2TokenValid(@RequestBody String token) {
		boolean tokenValid = false;
		try {
			jwtDecoder.decode(token);
			tokenValid = true;
		} catch (Exception e) {
			// nothing to do
		}
		return ResponseEntity.status(HttpStatus.OK).body(tokenValid);
	}
}
