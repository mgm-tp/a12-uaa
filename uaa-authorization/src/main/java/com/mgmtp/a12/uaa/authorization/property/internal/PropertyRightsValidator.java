// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.property.internal;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.core.GenericTypeResolver;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import com.mgmtp.a12.uaa.authorization.model.internal.ResourceWrapper;
import com.mgmtp.a12.uaa.authorization.property.JavaPropertyRight;

@Component
public class PropertyRightsValidator {

	@Inject
	private Optional<List<JavaPropertyRight<?, ?>>> propertyRights;

	public boolean maskData(Object resource, UserDetails principal) {
		Assert.notNull(principal, "Principal can't be NULL");
		Object rawResource = resource instanceof ResourceWrapper wrapper ? wrapper.getResource() : resource;
		return propertyRights.orElse(Collections.emptyList()).stream()
			.filter(
				validator -> GenericTypeResolver.resolveTypeArguments(validator.getClass(), JavaPropertyRight.class)[0].isAssignableFrom(
					rawResource.getClass()))
			.map(validator -> {
				validator.maskDataObject(rawResource, principal);
				return true;
			})
			.filter(Boolean::booleanValue)
			.findFirst()
			.orElse(Boolean.FALSE);
	}

	public boolean validateChanges(Object persistedResource, Object updatedResource, UserDetails principal) {
		return propertyRights.orElse(Collections.emptyList()).stream()
			.filter(Objects::nonNull)
			.filter(validator -> GenericTypeResolver.resolveTypeArguments(validator.getClass(), JavaPropertyRight.class)[0]
				.isAssignableFrom(updatedResource.getClass()))
			.map(validator -> validator.checkPropertyChangesObjects(persistedResource, updatedResource, principal))
			.findFirst()
			.orElse(Boolean.TRUE);
	}
}
