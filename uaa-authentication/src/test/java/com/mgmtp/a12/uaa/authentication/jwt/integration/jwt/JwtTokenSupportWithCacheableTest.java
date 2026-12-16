// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.integration.jwt;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authentication.internal.CacheStorageType;
import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenStorage;
import com.mgmtp.a12.uaa.authentication.jwt.internal.CacheableJwtTokenStorage;
import com.mgmtp.a12.uaa.authentication.jwt.internal.SimpleJwtTokenStorage;

@ExtendWith(SpringExtension.class)
public class JwtTokenSupportWithCacheableTest extends JwtTokenSupportTest {

	@Configuration
	@EnableCaching
	static class TestConfig extends JwtTokenSupportTest.TestConfig {

		@Bean
		@Primary
		public JwtTokenStorage createStorage() {
			return new CacheableJwtTokenStorage(new SimpleJwtTokenStorage(), cacheManager());
		}

		@Bean
		public CacheManager cacheManager() {
			return new ConcurrentMapCacheManager(CacheStorageType.JWT_TOKEN);
		}
	}

}
