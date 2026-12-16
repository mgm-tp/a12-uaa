// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.internal;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.security.core.userdetails.UserDetails;

public abstract class UAAUserDetails implements UserDetails {

	private ThreadLocal<AtomicInteger> permissionCheckLevel = ThreadLocal.withInitial(() -> new AtomicInteger(0));
	private boolean superUser = false;

	public UAAUserDetails() {
		//no code needed
	}

	public UAAUserDetails(boolean superUser) {
		this.superUser = superUser;
	}

	public boolean runPrivileged() {
		return (permissionCheckLevel.get().intValue() >= 1 || superUser);
	}

	public void permissionCheckStarted() {
		permissionCheckLevel.get().incrementAndGet();
	}

	public void permissionCheckFinished() {
		permissionCheckLevel.get().decrementAndGet();
	}

	public int getPermissionCheckLevel() {
		return permissionCheckLevel.get().get();
	}

}
