// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.oauth;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authentication.principal.RoleMappingDataHolder;
import com.mgmtp.a12.uaa.authentication.principal.RoleMappingLoader;
import com.mgmtp.a12.uaa.authentication.principal.internal.YamlRoleMappingLoader;

@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AccessRightLoaderTest {

	@Inject
	private RoleMappingLoader accessRightLoader;

	@Test
	public void checkLoader() {
		RoleMappingDataHolder dataHolder = accessRightLoader.loadData(null);
		Assertions.assertEquals(2, dataHolder.getRoles().size());
		Assertions.assertEquals(2, dataHolder.getRoleByName("guest").getAccessRights().size());
		Assertions.assertEquals(2, dataHolder.getRoleByName("admin").getAccessRights().size());

	}

	@Configuration
	static class TestConfig {

		@Bean
		public RoleMappingLoader createLoader() {
			return new YamlRoleMappingLoader(new ClassPathResource("access_rights.yaml"));
		}
	}

}
