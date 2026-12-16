// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security;

import com.mgmtp.a12.uaa.authorization.model.PropertyPermission;

/**
 * Mask data in a <code>resource</code> object.
 *
 */
public interface DataMasking {

	public <T> T maskData(T resource, PropertyPermission propertyPermission);

}
