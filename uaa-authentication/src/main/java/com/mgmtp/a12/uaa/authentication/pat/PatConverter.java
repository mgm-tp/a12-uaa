// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * Builds the principal of a PAT authentication from the stored token record. Declaring a bean of this type replaces the
 * default conversion.
 */
public interface PatConverter {

	/**
	 * @param record the stored token record of the presented token
	 * @return the principal of the authentication
	 */
	UserDetails convert(PatTokenRecord record);
}
