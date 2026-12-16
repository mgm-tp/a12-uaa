// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.autoconfigure.security.internal;

public class SecuredContext {
	private String path;
	private String scope;

	public SecuredContext(String path, String scope) {
		this.path = path.trim();
		this.scope = scope.trim();
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getScope() {
		return scope;
	}

	public void setScope(String scope) {
		this.scope = scope;
	}

	@Override
	public String toString() {
		return "SecuredContext [path=" + path + ", scope=" + scope + "]";
	}

}
