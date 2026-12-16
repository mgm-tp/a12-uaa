// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization;

import java.util.Set;

/**
 * Repository authorization callback which get callback after execution 
 * <code>@PreAuthorize("generateRepositoryPermissions()")</code> with generated filter(s)  
 *
 */
public interface RepositoryAuthorizationCallback {

	void filtersGenerated(Set<String> filters);

}
