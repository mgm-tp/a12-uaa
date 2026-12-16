// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model.internal;

/**
 * This wrapper class is mainly for wrapping an immutable resource.
 * By setter function, it supports to set back the immutable v after modifying process.
 */
public class ResourceWrapper {

	Object resource;

	public ResourceWrapper(Object resource) {
		this.resource = resource;
	}

	public Object getResource() {
		return resource;
	}

	public void setResource(Object resource) {
		this.resource = resource;
	}
}
