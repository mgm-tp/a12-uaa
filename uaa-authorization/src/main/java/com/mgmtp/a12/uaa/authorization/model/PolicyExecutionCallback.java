// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

public interface PolicyExecutionCallback {

	/**
	 * This function is triggered after a policy is executed.
	 * Useful to debug policy execution.
	 */
	void policyExecuted(String name, Object result);

	/**
	 * This function is triggered after target of a policy is executed.
	 * Useful to debug policy execution.
	 */
	void targetExecuted(String name, boolean result);

}