// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.inject.Inject;

import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.GenericTypeResolver;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;

public class PrincipalDataProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(PrincipalDataProcessor.class);

	private List<String> additionalProperties;

	@Inject
	private Optional<List<PropertyExtractor<?>>> propertyExtractors;

	public PrincipalDataProcessor(List<String> additionalProperties) {
		this.additionalProperties = Optional.ofNullable(additionalProperties).orElse(Collections.emptyList());
	}

	public <T> AbstractExtendedPrincipal<?> processUser(AbstractExtendedPrincipal<?> user, T payload) {
		propertyExtractors.orElse(Collections.emptyList()).stream()
			.filter(obj -> payload != null)
			.filter(extractor -> GenericTypeResolver.resolveTypeArgument(extractor.getClass(), PropertyExtractor.class).isAssignableFrom(payload.getClass()))
			.map(extractor -> extractProperties(user, extractor, payload))
			.flatMap(List::stream)
			.forEach(property -> processProperty(user, property));
		return user;

	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private List<Pair<String, String>> extractProperties(AbstractExtendedPrincipal<?> user, PropertyExtractor extractor, Object payload) {
		return additionalProperties.stream()
			.map(property -> ImmutablePair.of(property, extractor.extractProperty(user, payload, property)))
			.collect(Collectors.toList());
	}

	private void processProperty(AbstractExtendedPrincipal<?> user, Pair<String, String> property) {
		String propertyName = property.getKey();
		String propertyValue = property.getValue();
		LOGGER.debug("Received additional property [{}={}]", propertyName, propertyValue);
		try {
			if (PropertyUtils.isWriteable(user, propertyName)) {
				LOGGER.debug("Setting direct property [{}] on user object", propertyName);
				PropertyUtils.setSimpleProperty(user, propertyName, propertyValue);
				return;
			}
		} catch (Exception e) {
			LOGGER.warn("Unable to write to the property [{}] of an object type [{}]", propertyName, user.getClass().getName());
		}
		if (StringUtils.isNotBlank(propertyValue)) {
			LOGGER.debug("Adding property [{}] to value map", propertyName);
			user.addAdditionalProperty(propertyName, propertyValue);
		}
	}

}
