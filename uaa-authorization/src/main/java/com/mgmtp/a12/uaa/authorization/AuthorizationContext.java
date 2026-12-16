// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization;

import org.springframework.expression.spel.support.StandardEvaluationContext;

public interface AuthorizationContext {

	AuthorizationContextData getCurrentContext();

	void pushContext(AuthorizationContextData context);

	AuthorizationContextData popContext();
	
	void setExecutionEnvironment(StandardEvaluationContext evaluationContext);
	
	StandardEvaluationContext getExecutionEnvironment();
	
	void popExecutionEnvironment();
	
	void processCollection();
	
	void stopProcessCollection();

	/**
	 * This is for storing the masked returnObject after masking process.
	 * Only used when aiming to mask the immutable object.
	 *
	 * @param returnObject masked returnObject
	 */
	void setMaskedReturnObject(Object returnObject);

	Object getMaskedReturnObjectAndClear();
}
