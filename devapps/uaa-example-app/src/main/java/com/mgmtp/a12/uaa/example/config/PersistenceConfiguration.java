// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.config;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManagerFactory;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.mgmtp.a12.uaa.authorization.AuthorizationService;

@Configuration
@EnableTransactionManagement
public class PersistenceConfiguration {

	@Inject
	private AuthorizationService authorizationService;

	@Bean
	public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
		JpaTransactionManager transactionManager = new FilterAwareJpaTransactionManager(authorizationService);
		transactionManager.setEntityManagerFactory(entityManagerFactory);
		return transactionManager;
	}

}
