/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED "AS IS" AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.authentication.pat.management.internal.web;

import java.util.List;
import java.util.Map;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.pat.management.CreatedPat;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicyException;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationRequest;
import com.mgmtp.a12.uaa.authentication.pat.management.PatManagementService;
import com.mgmtp.a12.uaa.authentication.pat.management.PatNotFoundException;
import com.mgmtp.a12.uaa.authentication.pat.management.PatTokenView;

/**
 * Self-service endpoints for the token owner, mapped under the UAA context path at {@code /pat}.
 * <p>
 * {@code isNotPatAuthenticated()} makes token management unreachable <em>with</em> a personal access token, so a leaked
 * token can neither mint new tokens nor hide its own traces.
 */
@ConditionalOnAuthentication(AuthenticationType.PERSONAL_ACCESS_TOKEN)
@Controller
@ResponseBody
@RequestMapping("#{T(org.apache.commons.lang3.StringUtils).removeEnd('${mgmtp.a12.uaa.authentication.context-path:/}', '/')}/pat")
public class PatController {

	private static final Logger LOGGER = LoggerFactory.getLogger(PatController.class);

	private static final String MESSAGE_KEY = "message";

	@Inject
	private PatManagementService patManagementService;

	@PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	@PreAuthorize("isFullyAuthenticated() && isNotPatAuthenticated()")
	public ResponseEntity<CreatedPat> create(@RequestBody PatCreationRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(patManagementService.create(currentUsername(), request));
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@PreAuthorize("isFullyAuthenticated() && isNotPatAuthenticated()")
	public ResponseEntity<List<PatTokenView>> list() {
		return ResponseEntity.ok(patManagementService.list(currentUsername()));
	}

	@DeleteMapping(value = "{tokenId}")
	@PreAuthorize("isFullyAuthenticated() && isNotPatAuthenticated()")
	public ResponseEntity<Void> revoke(@PathVariable String tokenId) {
		patManagementService.revoke(tokenId, currentUsername());
		return ResponseEntity.noContent().build();
	}

	private String currentUsername() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null) {
			throw new IllegalStateException("No authentication in the security context.");
		}
		return authentication.getName();
	}

	@ExceptionHandler(PatCreationPolicyException.class)
	public ResponseEntity<Map<String, String>> handlePolicyRejection(PatCreationPolicyException exception) {
		LOGGER.debug("Rejected personal access token creation: {}", exception.getMessage());
		return ResponseEntity.badRequest().body(Map.of(MESSAGE_KEY, exception.getMessage()));
	}

	@ExceptionHandler(PatNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleNotFound(PatNotFoundException exception) {
		LOGGER.debug("Personal access token not accessible: {}", exception.getMessage());
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(MESSAGE_KEY, exception.getMessage()));
	}
}
