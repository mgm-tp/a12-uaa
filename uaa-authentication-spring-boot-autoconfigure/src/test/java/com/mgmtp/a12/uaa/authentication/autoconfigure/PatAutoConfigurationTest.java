/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED "AS IS" AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.authentication.autoconfigure;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;
import org.springframework.scheduling.config.CronTask;
import org.springframework.scheduling.config.ScheduledTask;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.internal.CacheStorageType;
import com.mgmtp.a12.uaa.authentication.pat.PatConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.internal.CacheablePatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.internal.PatTokenCleaner;
import com.mgmtp.a12.uaa.authentication.pat.internal.SimplePatTokenStore;

/**
 * Every bean here is conditional, and a condition that stops matching does not fail — it silently leaves the bean out.
 * Which is why these assertions exist: they are the only place the wiring is observable without starting an application.
 */
class PatAutoConfigurationTest {

	private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(ServletWebSecurityAutoConfiguration.class, PatAutoConfiguration.class))
			.withUserConfiguration(SupportConfig.class)
			.withPropertyValues("mgmtp.a12.uaa.authentication.types=PERSONAL_ACCESS_TOKEN");

	@Test
	void contributesNothingWithoutThePatAuthenticationType() {
		new WebApplicationContextRunner()
				.withConfiguration(AutoConfigurations.of(ServletWebSecurityAutoConfiguration.class, PatAutoConfiguration.class))
				.withUserConfiguration(SupportConfig.class)
				.withPropertyValues("mgmtp.a12.uaa.authentication.types=LOCAL",
						"mgmtp.a12.uaa.authentication.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=")
				.run(context -> Assertions.assertTrue(context.getBeansOfType(PatTokenStore.class).isEmpty()));
	}

	@Test
	void fallsBackToTheInMemoryStore() {
		runner.run(context -> {
			Assertions.assertInstanceOf(SimplePatTokenStore.class, context.getBean(PatTokenStore.class));
			Assertions.assertTrue(context.getBeansOfType(CacheablePatTokenStore.class).isEmpty());
			Assertions.assertNotNull(context.getBean(PasswordEncoder.class));
		});
	}

	@Test
	void aProjectStoreSuppressesTheInMemoryDefault() {
		runner.withUserConfiguration(ProjectStoreConfig.class).run(context -> {
			Assertions.assertEquals(1, context.getBeansOfType(PatTokenStore.class).size());
			Assertions.assertTrue(context.getBeansOfType(SimplePatTokenStore.class).isEmpty());
		});
	}

	/**
	 * The decorator is a second bean of the same type, so it has to be {@code @Primary} — and its own {@code delegate}
	 * parameter still has to resolve to the other store, which it does because Spring excludes self references while
	 * autowiring by type.
	 */
	@Test
	void theCachingDecoratorWinsInjectionAndStillWrapsTheOtherStore() {
		runner.withPropertyValues("mgmtp.a12.uaa.authentication.pat.cached-token-storage=true").run(context -> {
			Assertions.assertInstanceOf(CacheablePatTokenStore.class, context.getBean(PatTokenStore.class));
			Assertions.assertEquals(2, context.getBeansOfType(PatTokenStore.class).size());
			// the delegate is reached through the decorator: the in-memory store is empty, so a lookup must not fail
			Assertions.assertTrue(context.getBean(PatTokenStore.class).findById("nothing").isEmpty());
		});
	}

	/**
	 * The decorator is a {@code PatTokenStore} bean itself, and it is declared in an imported configuration — so it exists
	 * before the default store's {@code @ConditionalOnMissingBean} is evaluated. Unless that condition ignores the
	 * decorator, switching caching on removes the store the decorator was supposed to wrap, and the context fails to start
	 * with an unsatisfied dependency.
	 */
	@Test
	void theDefaultStoreSurvivesTheDecoratorBeingRegisteredFirst() {
		runner.withPropertyValues("mgmtp.a12.uaa.authentication.pat.cached-token-storage=true")
				.run(context -> Assertions.assertEquals(1, context.getBeansOfType(SimplePatTokenStore.class).size()));
	}

	/**
	 * With caching on, a project's own store is what gets wrapped: the decorator stays, the in-memory default does not
	 * come back.
	 */
	@Test
	void theDecoratorWrapsAProjectStoreToo() {
		runner.withUserConfiguration(ProjectStoreConfig.class)
				.withPropertyValues("mgmtp.a12.uaa.authentication.pat.cached-token-storage=true")
				.run(context -> {
					Assertions.assertEquals(2, context.getBeansOfType(PatTokenStore.class).size());
					Assertions.assertTrue(context.getBeansOfType(SimplePatTokenStore.class).isEmpty());
					Assertions.assertInstanceOf(CacheablePatTokenStore.class, context.getBean(PatTokenStore.class));
				});
	}

	@Test
	void theCleanUpJobIsAbsentByDefault() {
		runner.run(context -> Assertions.assertTrue(context.getBeansOfType(PatTokenCleaner.class).isEmpty()));
	}

	@Test
	void theCleanUpJobExistsWhenTheApplicationAsksForIt() {
		runner.withPropertyValues("mgmtp.a12.uaa.authentication.pat.cleanup.enabled=true")
				.run(context -> Assertions.assertNotNull(context.getBean(PatTokenCleaner.class)));
	}

	@Test
	void theCleanUpJobReadsTheConfiguredRetention() {
		runner.withPropertyValues("mgmtp.a12.uaa.authentication.pat.cleanup.enabled=true",
				"mgmtp.a12.uaa.authentication.pat.cleanup.retention=7d")
				.run(context -> Assertions.assertEquals(Duration.ofDays(7),
						context.getBean(AuthenticationProperties.class).getPat().getCleanup().getRetention()));
	}

	/**
	 * The cron sits in a {@code @Scheduled} placeholder, so its default is written a second time there. A typo in either
	 * spelling would only surface as a startup failure or as a job that never runs — these two assertions are what keeps
	 * the property and the placeholder in step.
	 */
	@Test
	void theCleanUpJobRunsDailyAtMidnightByDefault() {
		runner.withUserConfiguration(SchedulingConfig.class)
				.withPropertyValues("mgmtp.a12.uaa.authentication.pat.cleanup.enabled=true")
				.run(context -> Assertions.assertEquals(List.of("0 0 0 * * *"), cronExpressions(context)));
	}

	@Test
	void theCleanUpJobTakesTheConfiguredCron() {
		runner.withUserConfiguration(SchedulingConfig.class)
				.withPropertyValues("mgmtp.a12.uaa.authentication.pat.cleanup.enabled=true",
						"mgmtp.a12.uaa.authentication.pat.cleanup.cron=0 */2 * * * *")
				.run(context -> Assertions.assertEquals(List.of("0 */2 * * * *"), cronExpressions(context)));
	}

	private static List<String> cronExpressions(org.springframework.context.ApplicationContext context) {
		return context.getBean(ScheduledAnnotationBeanPostProcessor.class).getScheduledTasks().stream()
				.map(ScheduledTask::getTask)
				.filter(CronTask.class::isInstance)
				.map(task -> ((CronTask) task).getExpression())
				.toList();
	}

	/**
	 * Mirrors what {@code AuthenticationAutoConfiguration} contributes, without dragging the whole security setup into a
	 * test about conditions: the bound properties, and the one collaborator the security configurer injects.
	 */
	@Configuration
	@EnableConfigurationProperties(AuthenticationAutoconfigProperties.class)
	static class SupportConfig {

		@Bean
		AuthenticationProperties authenticationProperties(AuthenticationAutoconfigProperties properties) {
			return properties.getAuthentication();
		}

		@Bean
		PatConverter patConverter() {
			return record -> new User(record.getUsername(), "", List.of());
		}

		@Bean
		CacheManager cacheManager() {
			return new ConcurrentMapCacheManager(CacheStorageType.PAT_TOKEN);
		}
	}

	@Configuration
	@EnableScheduling
	static class SchedulingConfig {
		// @EnableScheduling is what resolves the cron placeholder of PatTokenCleaner; in an application it comes from
		// AuthenticationAutoConfiguration
	}

	@Configuration
	static class ProjectStoreConfig {

		@Bean
		PatTokenStore projectPatTokenStore() {
			return new PatTokenStore() {

				@Override
				public void store(PatTokenRecord record) {
					// a project store, not exercised here
				}

				@Override
				public Optional<PatTokenRecord> findById(String tokenId) {
					return Optional.empty();
				}

				@Override
				public List<PatTokenRecord> findByUsername(String username) {
					return List.of();
				}

				@Override
				public void update(PatTokenRecord record) {
					// a project store, not exercised here
				}

				@Override
				public int deleteExpired(Instant cutoff) {
					return 0;
				}
			};
		}
	}
}
