// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.saml2.provider.service.authentication.AbstractSaml2AuthenticationRequest;

import com.mgmtp.a12.uaa.authentication.internal.CacheStorageType;
import com.mgmtp.a12.uaa.authentication.internal.CacheUtils;

public class CacheableSamlAuthenticationRequestRepository implements UAASaml2AuthenticationRequestRepository {

	private UAASaml2AuthenticationRequestRepository samlRequestRepository;
	private CacheManager cacheManager;

	public CacheableSamlAuthenticationRequestRepository(UAASaml2AuthenticationRequestRepository samlrequestRepository, CacheManager cacheManager) {
		this.samlRequestRepository = samlrequestRepository;
		this.cacheManager = cacheManager;
		CacheUtils.verifyCaches(cacheManager, CacheStorageType.SAML_AUTHENTICATION_REQUEST);
	}

	@Override
	@Cacheable(value = CacheStorageType.SAML_AUTHENTICATION_REQUEST, key = "#root.target.getStateValue(#request)",
		condition = "#root.target.getStateValue(#request) != null", unless = "#result == null")
	public AbstractSaml2AuthenticationRequest loadAuthenticationRequest(HttpServletRequest request) {
		return samlRequestRepository.loadAuthenticationRequest(request);
	}

	@Override
	@Cacheable(value = CacheStorageType.SAML_AUTHENTICATION_REQUEST, key = "#root.target.getStateValue(#authenticationRequest)",
		condition = "#root.target.getStateValue(#authenticationRequest) != null", unless = "#result == null")
	public void saveAuthenticationRequest(AbstractSaml2AuthenticationRequest authenticationRequest, HttpServletRequest request, HttpServletResponse response) {
		samlRequestRepository.saveAuthenticationRequest(authenticationRequest, request, response);
		Cache cache = cacheManager.getCache(CacheStorageType.SAML_AUTHENTICATION_REQUEST);
		String stateValue = getStateValue(authenticationRequest);
		if (stateValue != null) {
			cache.put(stateValue, authenticationRequest);
		}
	}

	@Override
	@Cacheable(value = CacheStorageType.SAML_AUTHENTICATION_REQUEST, key = "#root.target.getStateValue(#request)",
		condition = "#root.target.getStateValue(#request) != null", unless = "#result == null")
	@CacheEvict(value = CacheStorageType.SAML_AUTHENTICATION_REQUEST, key = "#root.target.getStateValue(#request)",
		condition = "#root.target.getStateValue(#request) != null")
	public AbstractSaml2AuthenticationRequest removeAuthenticationRequest(HttpServletRequest request, HttpServletResponse response) {
		return samlRequestRepository.removeAuthenticationRequest(request, response);
	}

	@Override
	@CacheEvict(value = CacheStorageType.SAML_AUTHENTICATION_REQUEST, key = "#root.target.getStateValue(#data.samlAuthenticationRequest)",
		condition = "#root.target.getStateValue(#data.samlAuthenticationRequest) != null")
	public void delete(AuthenticationRequestData data) {
		samlRequestRepository.delete(data);
	}

}
