// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.integration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreFilter;

import com.mgmtp.a12.uaa.authorization.AuthorizationContext;
import com.mgmtp.a12.uaa.authorization.AuthorizationContextData;
import com.mgmtp.a12.uaa.authorization.AuthorizationContextHolder;
import com.mgmtp.a12.uaa.authorization.DecisionContext;
import com.mgmtp.a12.uaa.authorization.RepositoryAuthorizationCallback;

public class Service {

	@Inject
	private Repository repository;

	private boolean isRepositoryPolicyExecute;

	public boolean isRepositoryPolicyExecute() {
		return isRepositoryPolicyExecute;
	}

	public void setRepositoryPolicyExecute(boolean repositoryPolicyExecute) {
		isRepositoryPolicyExecute = repositoryPolicyExecute;
	}

	@PreAuthorize("hasUAAPermission('Test Scope Service')")
	public void aMethod() {
		repository.loadList();
		AuthorizationContext authorizationContext = AuthorizationContextHolder.getContext();
		AuthorizationContextData currentContext = authorizationContext.getCurrentContext();
		Assertions.assertNotNull(currentContext);
		Assertions.assertEquals("Test Scope Service", currentContext.getCurrentScope());

	}

	@PreAuthorize("hasUAAPermission('Test Data Preload')")
	public String aDataPreloadMethod(@DecisionContext("resource") String parameter) {
		return "SUCCESS";
	}

	@PreAuthorize("hasUAAPermission('Check Repository Auto Execute By Scope')")
	public boolean aMethodCallByRepository() {
		return isRepositoryPolicyExecute = true;
	}

	@PreAuthorize("hasUAAPermission('Test Scope Service')")
	public void repositoryPermissionWithAnnotation(RepositoryAuthorizationCallback callback) {
		repository.repositoryPermission(callback);
	}

	@PreAuthorize("hasUAAPermission('Test Scope')")
	public void repositoryPermissionWithAnnotationAndParameter(String parameter, RepositoryAuthorizationCallback callback) {
		repository.repositoryPermissionAndParameter(parameter, callback);
	}

	@PreAuthorize("hasUAAPermission('Test Scope Service')")
	public void throwException() {
		throw new RuntimeException("Failed");
	}

	@PostAuthorize("hasUAAPermission('Test Scope Service')")
	public void throwExceptionPost() {
		throw new RuntimeException("Failed");
	}

	@SuppressWarnings("unused")
	@PreFilter("hasUAAPermission('Test Scope Service', filterObject)")
	public void throwExceptionPreFilter(List<String> parameters) {
		throw new RuntimeException("Failed");
	}

	@PostFilter("hasUAAPermission('Test Scope Service', filterObject)")
	public Collection<String> throwExceptionPostFilter() {
		throw new RuntimeException("Failed");
	}

	@PreFilter("hasUAAPermission('Test Scope Service', filterObject)")
	public void methodWithPreFilter(List<String> parameters) {
		repository.acceptList(parameters);
	}

	@SuppressWarnings("unused")
	@PreFilter("hasUAAPermission('Test Scope Service', filterObject)")
	public void methodWithPreFilterAndInnerPostAuthorize(List<String> parameters) {
		repository.simplePostAuthorize();
	}

	@SuppressWarnings("unused")
	@PreFilter("hasUAAPermission('Test Scope Service', filterObject)")
	public void methodWithPrefilterCallRepositoryAndThrowException(List<String> parameters) {
		callInnerClass();
		throw new RuntimeException("Failed");
	}
	
	@PreAuthorize("hasUAAPermission('Test Scope Service', filterObject)")
	public void methodWithPreauthorizeCallRepositoryAndThrowException() {
		callInnerClass();
		throw new RuntimeException("Failed");
	}
	
	@PostAuthorize("hasUAAPermission('Test Scope Service')")
	public void methodWithPostAuthorizeCallRepositoryAndThrowException() {
		callInnerClassWithNoContext();
		throw new RuntimeException("Failed");
	}
	
	@PostFilter("hasUAAPermission('Test Scope Service', filterObject)")
	public void methodWithPostFilterCallRepositoryAndThrowException() {
		callInnerClassWithNoContext();
		throw new RuntimeException("Failed");
	}
	
	@SuppressWarnings("unused")
	@PreFilter("hasUAAPermission('Test Scope Service', filterObject)")
	public void methodWithPrefilterCallRepository(List<String> parameters) {
		callInnerClass();
	}
	
	@PreAuthorize("hasUAAPermission('Test Scope Service', filterObject)")
	public void methodWithPreauthorizeCallRepository() {
		callInnerClass();
	}
	
	@PostAuthorize("hasUAAPermission('Test Scope Service')")
	public void methodWithPostAuthorizeCallRepository() {
		callInnerClassWithNoContext();
	}
	
	@PostFilter("hasUAAPermission('Test Scope Service', filterObject)")
	public List<String> methodWithPostFilterCallRepository() {
		callInnerClassWithNoContext();
		return new ArrayList<>(Arrays.asList("1", "2"));
	}


	
	private void callInnerClassWithNoContext() {
		//with @PostAuthorize/Filter we have no context
		AuthorizationContext authorizationContext = AuthorizationContextHolder.getContext();
		repository.justAuthorization("123");
		Assertions.assertNull(authorizationContext.getCurrentContext());
		
		repository.callRepositoryByService("123");
		Assertions.assertNull(authorizationContext.getCurrentContext());
	}
	
	private void callInnerClass() {
		AuthorizationContext authorizationContext = AuthorizationContextHolder.getContext();
		repository.justAuthorization("123");
		AuthorizationContextData currentContext = authorizationContext.getCurrentContext();
		Assertions.assertNotNull(currentContext);
		Assertions.assertEquals("Test Scope Service", currentContext.getCurrentScope());
		
		repository.callRepositoryByService("123");
		currentContext = authorizationContext.getCurrentContext();
		Assertions.assertNotNull(currentContext);
		Assertions.assertEquals("Test Scope Service", currentContext.getCurrentScope());
	}

}
