// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.autoconfigure;

import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.client.rest.cache.CacheFlushEvent;
import com.mgmtp.a12.uaa.client.rest.cache.internal.CacheService;

@Component
public class CleanCacheEventListener {

	@Inject
	private Optional<CacheService> cacheService;

	@EventListener
	public void onFlush(CacheFlushEvent event) {
		cacheService.ifPresent(service -> service.flush(event.getEndpointPath()));
	}
}
