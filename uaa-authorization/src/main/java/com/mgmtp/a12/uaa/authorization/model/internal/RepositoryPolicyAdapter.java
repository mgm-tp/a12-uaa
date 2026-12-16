// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model.internal;

import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.Gson;
import com.mgmtp.a12.uaa.authorization.exception.InvalidAuthorizationDefinitionException;
import com.mgmtp.a12.uaa.authorization.model.RepositoryPolicy;

import tools.jackson.databind.annotation.JsonDeserialize;

public class RepositoryPolicyAdapter extends RepositoryPolicy {
	private static final Logger LOGGER = LoggerFactory.getLogger(RepositoryPolicyAdapter.class);
	private static final String TEMPLATES_FIELD = "templates";

	@JsonDeserialize(as = LinkedHashSet.class)
	@JsonProperty("templates")
	private Set<Object> templatesAdapter = new LinkedHashSet<>();

	public Set<Object> getTemplatesAdapter() {
		return templatesAdapter;
	}

	void setTemplatesAdapter(Set<Object> templatesAdapter) {
		this.templatesAdapter = templatesAdapter;
	}

	public RepositoryPolicy toRepositoryPolicy() {
		try {
			Field templatesField = this.getClass().getSuperclass().getDeclaredField(TEMPLATES_FIELD);
			templatesField.setAccessible(true);
			templatesField.set(this, this.templatesAdapter.stream().map(tem ->
				(tem instanceof Map) ? new Gson().toJson(tem, Map.class) : tem.toString()
			).collect(Collectors.toCollection(LinkedHashSet::new)));
		} catch (Exception e) {
			String message = "Unable to populate the field [%s] of [%s] from the [%d] configured template(s) %s"
				.formatted(TEMPLATES_FIELD, RepositoryPolicy.class.getName(), templatesAdapter.size(), templatesAdapter);
			LOGGER.error(message, e);
			throw new InvalidAuthorizationDefinitionException(message, e);
		}
		return this;
	}
}
