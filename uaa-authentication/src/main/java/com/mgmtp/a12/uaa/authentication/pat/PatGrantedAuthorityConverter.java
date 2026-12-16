// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

/**
 * Resolves the authorities of a PAT principal. A token carries no authorities of its own, so they are resolved for the
 * token owner on every authentication. Declaring a bean of this type is how an application supplies them.
 */
public interface PatGrantedAuthorityConverter {

	/**
	 * @param record the stored token record of the presented token
	 * @return the authorities of the token owner
	 */
	Collection<? extends GrantedAuthority> convert(PatTokenRecord record);
}
