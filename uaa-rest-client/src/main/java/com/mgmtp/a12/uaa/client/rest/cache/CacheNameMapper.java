// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.cache;

import org.springframework.http.HttpRequest;

/**
 * Map a request URI into a cache region. 
 *
 */
public interface CacheNameMapper {

	boolean match(HttpRequest request);

	String computeCacheName(HttpRequest request);

}
