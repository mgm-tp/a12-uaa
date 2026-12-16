// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.store;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.TokenRefresher;
import com.mgmtp.a12.uaa.client.rest.auth.TokenValidator;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.RefreshTokenScheduler;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

public class PersistingAuthorizationDataStore implements AuthorizationDataStore {

	private static final Logger LOGGER = LoggerFactory.getLogger(PersistingAuthorizationDataStore.class);

	private static final Integer MAXIMUM_RETRIES = 2;

	private ObjectMapper objectMapper;
	private Path store;
	private TokenRefresher tokenRefresher;
	private TokenValidator tokenValidator;
	private RefreshTokenScheduler refreshTokenScheduler;

	public PersistingAuthorizationDataStore(Path store, TokenRefresher tokenRefresher, TokenValidator tokenValidator,
		RefreshTokenScheduler refreshTokenScheduler) {
		this.store = store;
		this.tokenRefresher = tokenRefresher;
		this.tokenValidator = tokenValidator;
		this.refreshTokenScheduler = refreshTokenScheduler;
		this.objectMapper = JsonMapper.builder().build();
	}

	@Override
	public AuthorizationData getAuthorizationData() {
		try {
			byte[] storageBytes = Files.readAllBytes(store);
			if (storageBytes.length > 0) {
				AuthorizationData authorizationData = objectMapper.readValue(storageBytes, AuthorizationData.class);
				String token = authorizationData.getAuthenticationToken();
				//Check if the token itself is valid on server.
				if (authorizationData.isValid() && tokenValidator.isTokenValid(token)) {
					try {
						refreshTokenScheduler.scheduleTokenRenewal(tokenRefresher, this, authorizationData.getTokenRenewInSeconds(), MAXIMUM_RETRIES);
					} catch (RuntimeException e) {
						LOGGER.error("The stored token is valid, but its renewal could not be scheduled. "
							+ "The token stays valid and will not be renewed automatically.", e);
					}
					LOGGER.info("Loaded stored token from file [{}]", store.toAbsolutePath());
					return authorizationData;
				}
			}
		} catch (NoSuchFileException e) {
			//stay silent
		} catch (Exception e) {
			LOGGER.error("Unable to deserialize authorization store [{}]", store.toAbsolutePath(), e);
		}
		return null;
	}

	@Override
	public void setAuthorizationData(AuthorizationData authorizationData) {
		try {
			objectMapper.writeValue(store.toFile(), authorizationData);
			LOGGER.info("Persisting authorization data to file [{}]", store.toAbsolutePath());
		} catch (Exception e) {
			LOGGER.error("Unable to persist authorization store [{}]", store.toAbsolutePath(), e);
		}
	}

	@Override
	public void cleanUpAuthorizationStore() {
		try {
			Files.write(store, new byte[0], StandardOpenOption.TRUNCATE_EXISTING);
		} catch (IOException e) {
			LOGGER.error("Unable to clean authorization store [{}]", store.toAbsolutePath(), e);
		}
	}
}
