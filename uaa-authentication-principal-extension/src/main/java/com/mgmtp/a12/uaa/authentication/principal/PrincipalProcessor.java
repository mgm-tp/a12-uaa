// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import java.util.Collection;
import java.util.Optional;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.local.UAAExtendedPrincipalDataLoader;
import com.mgmtp.a12.uaa.authentication.principal.a12internal.RoleMappingProcessor;
import com.mgmtp.a12.uaa.authentication.principal.internal.PrincipalDataProcessor;

/**
 * Encapsulate steps which are used to create a principal. This class is not intended to be sub-classed or replaced since all steps are extensible.
 * <ul>
 * <li>Load extended data.</li>
 * <li>Create  user by a factory.</li>
 * <li>Process roles/access right(s).</li>
 * <li>Process additional user data.</li>
 * </ul>
 */
@Component
public final class PrincipalProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(PrincipalProcessor.class);

	@Inject
	private RoleMappingProcessor roleMappingProcessor;
	@Inject
	private PrincipalFactory principalFactory;
	@Inject
	private PrincipalDataProcessor principalDataProcessor;
	@Inject
	private Optional<UAAExtendedPrincipalDataLoader> extendedPrincipalDataLoader;

	public AbstractExtendedPrincipal<?> createPrincipal(String userName, Collection<? extends GrantedAuthority> authorities, Object data) {
		Object extendedPrincipalData = extendedPrincipalDataLoader.map(loader -> loader.loadExtendedPrincipalData(userName)).orElse(null);
		AbstractExtendedPrincipal<?> user = principalFactory.createPrincipal(userName, "***", authorities, extendedPrincipalData);
		user = roleMappingProcessor.populateRightsFromSource(user, data);
		AbstractExtendedPrincipal<?> principalUser = principalDataProcessor.processUser(user, data);
		LOGGER.debug("Principal has been created [{}] with initial authorities [{}].", principalUser, authorities );
		return principalUser;
	}
}
