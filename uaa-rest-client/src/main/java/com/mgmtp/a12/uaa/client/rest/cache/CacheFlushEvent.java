// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.cache;

import org.springframework.context.ApplicationEvent;

/**
 * For Flush cache
 */
public class CacheFlushEvent extends ApplicationEvent {

	private String endpointPath;

	/**
	 * Event for flushing complete cache region.
	 *
	 * @param source Event source
	 * @param endpointPath Endpoint path
	 */
	public CacheFlushEvent(Object source, String endpointPath) {
		super(source);
		this.endpointPath = endpointPath;
	}

	public String getEndpointPath() {
		return endpointPath;
	}

}
