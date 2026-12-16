// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.saml2.provider.service.web.authentication.logout.Saml2LogoutRequestRepository;

public interface UaaSaml2LogoutRequestRepository extends Saml2LogoutRequestRepository {

	Optional<LogoutRequestData> removeLogoutRequestAndGetToken(HttpServletRequest request, HttpServletResponse response);

	default Collection<LogoutRequestData> loadAll() {
		return Collections.emptyList();
	}

	default void delete(LogoutRequestData data) {
		//nothing needed
	}

}
