// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization;

import java.util.Map;

public class AuthorizationContextData {

	private String currentScope;
	private Object currentResource;
	private Map<String, Object> variables;
	private boolean collectionProcessing = false;

	public AuthorizationContextData(String currentScope, Object currentResource, Map<String, Object> variables) {
		this.currentScope = currentScope;
		this.currentResource = currentResource;
		this.variables = variables;
	}

	public String getCurrentScope() {
		return currentScope;
	}

	public Object getCurrentResource() {
		return currentResource;
	}

	public Map<String, Object> getVariables() {
		return variables;
	}

	public boolean isCollectionProcessing() {
		return collectionProcessing;
	}

	public void setCollectionProcessing(boolean collectionProcessing) {
		this.collectionProcessing = collectionProcessing;
	}

	@Override
	public String toString() {
		return "AuthorizationContextData [currentScope=" + currentScope + ", currentResource=" + currentResource + ", variables=" + variables
			+ ", collectionProcessing=" + collectionProcessing + "]";
	}

}
