// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.autoconfigure.web;

import jakarta.inject.Inject;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionService;

@Controller
@RequestMapping("#{T(org.apache.commons.lang3.StringUtils).removeEnd('${mgmtp.a12.uaa.authorization.web.context-path:/}', '/')}/uaa-authorization")
public class AdminController {

	@Inject
	private AuthorizationDefinitionService authorizationDefinitionService;

	@GetMapping("/reloadRules")
	@PreAuthorize("isFullyAuthenticated() && hasUAAPermission('Reload Rules')")
	@ResponseBody
	public String reloadRules() {
		authorizationDefinitionService.reloadRules();
		return "OK";
	}

}
