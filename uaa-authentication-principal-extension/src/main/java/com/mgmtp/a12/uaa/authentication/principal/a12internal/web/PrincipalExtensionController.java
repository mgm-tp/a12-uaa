// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.a12internal.web;

import jakarta.inject.Inject;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.mgmtp.a12.uaa.authentication.principal.a12internal.RoleMappingProcessor;

@Controller
@ResponseBody
@RequestMapping("#{T(org.apache.commons.lang3.StringUtils).removeEnd('${mgmtp.a12.uaa.authentication.context-path:/}', '/')}/principal-extension")
public class PrincipalExtensionController {

	@Inject
	private RoleMappingProcessor roleMappingProcessor;

	@PostMapping(value = "roleMapping", produces = MediaType.APPLICATION_JSON_VALUE)
	@PreAuthorize("isFullyAuthenticated() && hasUAAPermission('Upload Role Access Rights Mapping Rule')")
	public ResponseEntity<?> uploadAccessRightMapping(@RequestBody String data) {
		roleMappingProcessor.updateMappingData(data);
		return ResponseEntity.status(HttpStatus.OK).build();
	}
}
