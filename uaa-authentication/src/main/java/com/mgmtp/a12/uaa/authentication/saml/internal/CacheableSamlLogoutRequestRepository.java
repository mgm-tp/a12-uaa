// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.util.Collection;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.saml2.provider.service.authentication.logout.Saml2LogoutRequest;

import com.mgmtp.a12.uaa.authentication.internal.CacheStorageType;
import com.mgmtp.a12.uaa.authentication.internal.CacheUtils;
import com.mgmtp.a12.uaa.authentication.saml.LogoutRequestData;
import com.mgmtp.a12.uaa.authentication.saml.UaaSaml2LogoutRequestRepository;

public class CacheableSamlLogoutRequestRepository implements UaaSaml2LogoutRequestRepository, SamlRepositorySupport {

	private UaaSaml2LogoutRequestRepository samlRequestRepository;
	private CacheManager cacheManager;

	public CacheableSamlLogoutRequestRepository(UaaSaml2LogoutRequestRepository samlRequestRepository, CacheManager cacheManager) {
		this.samlRequestRepository = samlRequestRepository;
		this.cacheManager = cacheManager;
		CacheUtils.verifyCaches(cacheManager, CacheStorageType.SAML_LOGOUT_REQUEST);
	}

	@Override
	@Cacheable(value = CacheStorageType.SAML_LOGOUT_REQUEST, key = "#root.target.getStateValue(#request)", unless = "#result == null")
	public Saml2LogoutRequest loadLogoutRequest(HttpServletRequest request) {
		return samlRequestRepository.loadLogoutRequest(request);
	}

	@Override
	public void saveLogoutRequest(Saml2LogoutRequest logoutRequest, HttpServletRequest request, HttpServletResponse response) {
		Cache requestCache = cacheManager.getCache(CacheStorageType.SAML_LOGOUT_REQUEST);
		requestCache.put(getStateValue(logoutRequest), logoutRequest);
		samlRequestRepository.saveLogoutRequest(logoutRequest, request, response);
	}

	@Override
	@Cacheable(value = CacheStorageType.SAML_LOGOUT_REQUEST, key = "#root.target.getStateValue(#request)", unless = "#result == null")
	public Saml2LogoutRequest removeLogoutRequest(HttpServletRequest request, HttpServletResponse response) {
		//entry is removed in success handler at the end of the process see #removeLogoutRequestAndGetToken
		return samlRequestRepository.removeLogoutRequest(request, response);
	}

	@Override
	@CacheEvict(value = CacheStorageType.SAML_LOGOUT_REQUEST,
		key = "#root.target.getStateValue(#request)", condition = "#root.target.getStateValue(#request) != null")
	public Optional<LogoutRequestData> removeLogoutRequestAndGetToken(HttpServletRequest request, HttpServletResponse response) {
		return samlRequestRepository.removeLogoutRequestAndGetToken(request, response);
	}

	@Override
	public Collection<LogoutRequestData> loadAll() {
		return samlRequestRepository.loadAll();
	}

	@CacheEvict(value = CacheStorageType.SAML_LOGOUT_REQUEST, key = "#root.target.getStateValue(#data.logoutRequest)")
	@Override
	public void delete(LogoutRequestData data) {
		samlRequestRepository.delete(data);
	}
}
