// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.autoconfigure;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import com.mgmtp.a12.uaa.authorization.config.common.EnabledProperty;
import com.mgmtp.a12.uaa.authorization.internal.validation.ClassPathNotFound;
import com.mgmtp.a12.uaa.authorization.model.PolicyType;

@ConfigurationProperties("mgmtp.a12.uaa.authorization")
@Validated
public class AuthorizationAutoconfigProperties {

	@ClassPathNotFound(message = "The Authorization Definition Json file can not be found")
	private String authorizationDefinition;
	private List<String> childAuthorizationDefinitions;
	private EnabledProperty securityOnStartUp = new EnabledProperty(false);
	private PolicyProperties policy = new PolicyProperties();
	private List<String> scanEntityPackages = Arrays.asList("com.mgmtp");

	public String getAuthorizationDefinition() {
		return authorizationDefinition;
	}

	public void setAuthorizationDefinition(String definitionResource) {
		this.authorizationDefinition = definitionResource;
	}

	public List<String> getChildAuthorizationDefinitions() {
		return childAuthorizationDefinitions;
	}

	public void setChildAuthorizationDefinitions(List<String> additionalDefinitionResources) {
		this.childAuthorizationDefinitions = additionalDefinitionResources;
	}

	public EnabledProperty getSecurityOnStartUp() {
		return securityOnStartUp;
	}

	public void setSecurityOnStartUp(EnabledProperty securityOnStartUp) {
		this.securityOnStartUp = securityOnStartUp;
	}

	public PolicyProperties getPolicy() {
		return policy;
	}

	public void setPolicy(PolicyProperties policy) {
		this.policy = policy;
	}

	public List<String> getScanEntityPackages() {
		return scanEntityPackages;
	}

	public void setScanEntityPackages(List<String> entityPckageScan) {
		this.scanEntityPackages = entityPckageScan;
	}

	@Override
	public String toString() {
		return "AuthorizationAutoconfigProperties [authorizationDefinition=" + authorizationDefinition + ", childAuthorizationDefinitions="
			+ childAuthorizationDefinitions + ", securityOnStartUp=" + securityOnStartUp + ", policy=" + policy + ", entityPckageScan=" + scanEntityPackages
			+ "]";
	}

	public static class PolicyProperties {
		@NotNull
		private Collection<PolicyType> types = Arrays.asList(PolicyType.SpEL);

		public Collection<PolicyType> getTypes() {
			return types;
		}

		public void setTypes(Collection<PolicyType> types) {
			this.types = types;
		}

	}

}
