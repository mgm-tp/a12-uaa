// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.exception;

import org.springframework.security.access.AccessDeniedException;

import com.mgmtp.a12.uaa.authorization.model.AbstractPolicy;

public class DuplicatePolicyException extends AccessDeniedException {

	public DuplicatePolicyException(AbstractPolicy policy1, AbstractPolicy policy2) {
		super("Duplicate Policies [%s] and [%s]".formatted(policy1, policy2));
	}

}
