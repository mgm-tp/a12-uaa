// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model.internal;

import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonMerge;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mgmtp.a12.uaa.authorization.exception.InvalidAuthorizationDefinitionException;
import com.mgmtp.a12.uaa.authorization.model.AuthorizationDefinition;

import tools.jackson.databind.annotation.JsonDeserialize;

public class AuthorizationDefinitionAdapter extends AuthorizationDefinition {
	private static final Logger LOGGER = LoggerFactory.getLogger(AuthorizationDefinitionAdapter.class);
	private static String REPOSITORY_POLICIES_FIELD = "repositoryPolicies";
	@JsonMerge
	@JsonProperty("repositoryPolicies")
	@JsonDeserialize(as = LinkedHashSet.class)
	private Set<RepositoryPolicyAdapter> repositoryPoliciesAdapter = new LinkedHashSet<>();

	public Set<RepositoryPolicyAdapter> getRepositoryPoliciesAdapter() {
		return repositoryPoliciesAdapter;
	}

	void setRepositoryPoliciesAdapter(
		Set<RepositoryPolicyAdapter> repositoryPoliciesAdapter) {
		this.repositoryPoliciesAdapter = repositoryPoliciesAdapter;
	}

	public void toRepositoryPolicies() {
		try {
			Field templatesField = this.getClass().getSuperclass().getDeclaredField(REPOSITORY_POLICIES_FIELD);
			templatesField.setAccessible(true);
			templatesField.set(this, repositoryPoliciesAdapter.stream()
				.map(RepositoryPolicyAdapter::toRepositoryPolicy)
				.collect(Collectors.toCollection(LinkedHashSet::new)));
		} catch (InvalidAuthorizationDefinitionException e) {
			// Raised by RepositoryPolicyAdapter and already names the offending policy templates.
			throw e;
		} catch (Exception e) {
			String message = "Unable to populate the field [%s] of [%s] from the [%d] configured repository policy/policies. Definition description [%s]"
				.formatted(REPOSITORY_POLICIES_FIELD, AuthorizationDefinition.class.getName(), repositoryPoliciesAdapter.size(), getDescription());
			LOGGER.error(message, e);
			throw new InvalidAuthorizationDefinitionException(message, e);
		}
	}
}
