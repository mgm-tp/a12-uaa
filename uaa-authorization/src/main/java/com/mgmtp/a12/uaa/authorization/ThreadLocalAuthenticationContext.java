// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization;

import java.util.Optional;
import java.util.Stack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.expression.spel.support.StandardEvaluationContext;

public class ThreadLocalAuthenticationContext implements AuthorizationContext {

	private static final Logger LOGGER = LoggerFactory.getLogger(ThreadLocalAuthenticationContext.class);

	private ThreadLocal<Stack<AuthorizationContextData>> contextData = ThreadLocal.withInitial(() -> new Stack<>());
	private ThreadLocal<Stack<StandardEvaluationContext>> executionEnvironment = ThreadLocal.withInitial(() -> new Stack<>());
	private ThreadLocal<Boolean> collectionProcessing = ThreadLocal.withInitial(() -> Boolean.FALSE);
	private ThreadLocal<Object> maskedReturnObject = new ThreadLocal<>();

	@Override
	public AuthorizationContextData getCurrentContext() {
		Stack<AuthorizationContextData> dataStack = contextData.get();
		if (dataStack.isEmpty()) {
			LOGGER.debug("Current context is empty");
			return null;
		}
		AuthorizationContextData authorizationContextData = dataStack.lastElement();
		LOGGER.debug("Current context: [{}]", authorizationContextData);
		return authorizationContextData;
	}

	@Override
	public void pushContext(AuthorizationContextData context) {
		context.setCollectionProcessing(collectionProcessing.get());
		LOGGER.debug("Pushing new context: [{}]", context);
		this.contextData.get().push(context);
	}

	@Override
	public AuthorizationContextData popContext() {
		maskedReturnObject.remove();
		Stack<AuthorizationContextData> authorizationContextDataStack = contextData.get();
		if (authorizationContextDataStack.empty()) {
			return null;
		}
		AuthorizationContextData authorizationContextData = popContextData();
		if (authorizationContextDataStack.empty()) {
			popExecutionEnvironment();
		}
		return authorizationContextData;
	}

	private AuthorizationContextData popContextData() {
		Stack<AuthorizationContextData> authorizationContextDataStack = contextData.get();
		AuthorizationContextData authorizationContextData = authorizationContextDataStack.pop();
		//we need to pop all collection processing
		LOGGER.debug("Popping context: [{}]", authorizationContextData);
		while (!authorizationContextDataStack.empty() && authorizationContextDataStack.peek().isCollectionProcessing()
			&& authorizationContextData.isCollectionProcessing()) {
			authorizationContextDataStack.pop();
			LOGGER.debug("... Popping collection context: [{}]", authorizationContextData);
		}
		return authorizationContextData;
	}

	@Override
	public void setExecutionEnvironment(StandardEvaluationContext evaluationContext) {
		StandardEvaluationContext currentExecutionEnvironment = getExecutionEnvironment();
		//only new execution env must be added
		if (currentExecutionEnvironment != evaluationContext) {
			LOGGER.debug("Setting execution environment [{}]", evaluationContext);
			executionEnvironment.get().push(evaluationContext);
			
		}
	}

	@Override
	public StandardEvaluationContext getExecutionEnvironment() {
		return Optional.of(executionEnvironment.get())
			.filter(stack -> !stack.empty())
			.map(Stack::peek)
			.orElse(null);
	}

	@Override
	public void processCollection() {
		LOGGER.debug("Indicate collection processing");
		collectionProcessing.set(Boolean.TRUE);
	}

	@Override
	public void stopProcessCollection() {
		LOGGER.debug("Indicate finished collection processing");
		collectionProcessing.set(Boolean.FALSE);
	}

	@Override
	public void setMaskedReturnObject(Object returnObject) {
		maskedReturnObject.set(returnObject);
	}

	@Override
	public Object getMaskedReturnObjectAndClear() {
		Object object = maskedReturnObject.get();
		maskedReturnObject.remove();
		return object;
	}

	@Override
	public void popExecutionEnvironment() {
		Stack<StandardEvaluationContext> executionEnvironmentsStack = executionEnvironment.get();
		if (executionEnvironmentsStack.isEmpty()) {
			return;
		}
		StandardEvaluationContext currentExecutionEnvironment = executionEnvironmentsStack.pop();
		LOGGER.debug("Popping execution environment: [{}]", currentExecutionEnvironment);
		
	}
}
