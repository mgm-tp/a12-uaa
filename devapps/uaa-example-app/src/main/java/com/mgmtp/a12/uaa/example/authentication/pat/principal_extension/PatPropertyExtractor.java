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
package com.mgmtp.a12.uaa.example.authentication.pat.principal_extension;

import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;
import com.mgmtp.a12.uaa.example.authentication.pat.PatPrincipalSource;

/**
 * Supplies the additional principal properties a PAT-authenticated request needs for authorization.
 * <p>
 * The example's authorization definition guards {@code /loadAllCompanies} with
 * {@code hasRole('Manager') && principal.nationality == 'VN'}. A token record carries no user profile, so without an
 * extractor {@code nationality} stays {@code null} and a valid token is still denied with 403.
 * <p>
 * Active only while the example resolves PAT principals locally. With
 * {@value PatPrincipalSource#KEYCLOAK_PRINCIPALS_PROPERTY} set to {@code true} the extractor of
 * {@code uaa-authentication-pat-keycloak} takes over and reads the same attribute from the Keycloak user.
 */
@Component
@Profile("principal")
@ConditionalOnAuthentication(AuthenticationType.PERSONAL_ACCESS_TOKEN)
@ConditionalOnProperty(
		name = PatPrincipalSource.KEYCLOAK_PRINCIPALS_PROPERTY,
		havingValue = "false",
		matchIfMissing = true)
public class PatPropertyExtractor implements PropertyExtractor<PatTokenRecord> {

	@Override
	public String extractProperty(AbstractExtendedPrincipal<?> user, PatTokenRecord payload, String propertyName) {
		// the local users of this example are all Vietnamese; a real project reads this from its own user store
		if (StringUtils.equals(propertyName, "nationality")) {
			return "VN";
		}
		return null;
	}
}
