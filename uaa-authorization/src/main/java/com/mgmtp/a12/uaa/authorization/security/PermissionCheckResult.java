// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import jakarta.annotation.Generated;

import com.mgmtp.a12.uaa.authorization.model.PolicyAware;

public class PermissionCheckResult<T extends PolicyAware> {

	private boolean passed;
	private List<PermissionEvaluationResult<T>> permissionEvaluationResult;
	/**
	 * When masking an immutable resource it is unable to modify directly the resource.
	 * This field is responsible to keep the modified resource after masking (if occurred).
	 * <p>
	 * Note: This field is only set when authorization is processed through {@link com.mgmtp.a12.uaa.authorization.AuthorizationService}
	 */
	private Object immutableResourceAfterMasking;

	@Generated("SparkTools")
	private PermissionCheckResult(Builder<T> builder) {
		this.passed = builder.passed;
		this.permissionEvaluationResult = builder.permissionEvaluationResult;
	}

	public boolean isPassed() {
		return passed;
	}

	public boolean isNotPassed() {
		return !passed;
	}

	public List<T> getPassedPermissions() {
		return permissionEvaluationResult.stream()
			.filter(PermissionEvaluationResult::isPassed)
			.map(PermissionEvaluationResult::getPermission)
			.collect(Collectors.toList());
	}

	public List<T> getFailedPermissions() {
		return permissionEvaluationResult.stream()
			.filter(Predicate.not(PermissionEvaluationResult::isPassed))
			.map(PermissionEvaluationResult::getPermission)
			.collect(Collectors.toList());
	}

	public List<PermissionEvaluationResult<T>> getPermissionEvaluationResult() {
		return permissionEvaluationResult;
	}

	public Object getImmutableResourceAfterMasking() {
		return immutableResourceAfterMasking;
	}

	public void setImmutableResourceAfterMasking(Object immutableResourceAfterMasking) {
		this.immutableResourceAfterMasking = immutableResourceAfterMasking;
	}

	@Override
	public String toString() {
		return "PermissionCheckResult [passed=" + passed + ", permissionEvaluationResult=" + permissionEvaluationResult + "]";
	}

	@Generated("SparkTools")
	public static <T extends PolicyAware> Builder<T> builderFrom(PermissionCheckResult<T> permissionCheckResult) {
		return new Builder<T>(permissionCheckResult);
	}

	@Generated("SparkTools")
	public static final class Builder<T extends PolicyAware> {
		private boolean passed;
		private List<PermissionEvaluationResult<T>> permissionEvaluationResult = Collections.emptyList();

		public Builder(boolean passed, List<PermissionEvaluationResult<T>> permissionEvaluationResult) {
			this.passed = passed;
			this.permissionEvaluationResult = permissionEvaluationResult;
		}

		private Builder(PermissionCheckResult<T> permissionCheckResult) {
			this.passed = permissionCheckResult.passed;
			this.permissionEvaluationResult = permissionCheckResult.permissionEvaluationResult;
		}

		public void addPermissionEvaluationResult(PermissionEvaluationResult<T> permissionEvaluationResult) {
			this.permissionEvaluationResult.add(permissionEvaluationResult);
		}

		public PermissionCheckResult<T> build() {
			return new PermissionCheckResult<T>(this);
		}
	}

}
