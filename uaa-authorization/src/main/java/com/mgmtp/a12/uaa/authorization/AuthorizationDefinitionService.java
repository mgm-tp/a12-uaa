// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;

import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ResourceLoader;

import com.mgmtp.a12.uaa.authorization.exception.InvalidAuthorizationDefinitionException;
import com.mgmtp.a12.uaa.authorization.internal.InMemoryAuthorizationDefinitionDataHolder;
import com.mgmtp.a12.uaa.authorization.internal.RuntimeAuthorizationDefinitionRepository;
import com.mgmtp.a12.uaa.authorization.internal.introspection.AuthorizationIntrospector;
import com.mgmtp.a12.uaa.authorization.internal.introspection.AuthorizationIntrospectorFactory;
import com.mgmtp.a12.uaa.authorization.model.AuthorizationDefinition;
import com.mgmtp.a12.uaa.authorization.model.internal.AuthorizationDefinitionAdapter;
import com.mgmtp.a12.uaa.authorization.schema.internal.SchemaValidator;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.json.JsonMapper;

public class AuthorizationDefinitionService {
	private static final Logger LOGGER = LoggerFactory.getLogger(AuthorizationDefinitionService.class);
	private final String parentPath;
	private final List<String> childPaths;

	private static final ObjectMapper mapper = JsonMapper.builder()
		.defaultMergeable(Boolean.FALSE)
		.build();

	@Inject
	private ApplicationContext applicationContext;
	@Inject
	private ResourceLoader resourceLoader;
	@Inject
	private Environment environment;
	@Inject
	private RuntimeAuthorizationDefinitionRepository authorizationDefRepository;
	private SchemaValidator schemaValidator;

	public AuthorizationDefinitionService(String parentPath, List<String> childPaths) {
		this.parentPath = parentPath;
		this.childPaths = childPaths;
	}

	@PostConstruct
	void setUp() {
		schemaValidator = new SchemaValidator(resourceLoader, mapper);
		loadRules();
	}

	void loadRules() {
		List<String> definitionPaths = definitionPaths();
		try {
			List<String> errors = schemaValidator.validateAuthorizationFile(parentPath, childPaths);
			if (!errors.isEmpty()) {
				errors.forEach(LOGGER::error);
				throw new InvalidAuthorizationDefinitionException(
					"The authorization definition files %s failed the schema validation with [%d] error(s), the errors are logged above."
						.formatted(definitionPaths, errors.size()));
			}
			AuthorizationDefinition parent = readFiles(Collections.singletonList(parentPath));
			AuthorizationDefinition child = readFiles(childPaths);
			InMemoryAuthorizationDefinitionDataHolder.initNewData(parent, child);
			AuthorizationIntrospectorFactory.getInstance(authorizationDefRepository, environment)
				.allIntrospectors()
				.forEach(AuthorizationIntrospector::process);
		} catch (InvalidAuthorizationDefinitionException | IllegalArgumentException e) {
			throw e;
		} catch (Exception e) {
			throw new IllegalArgumentException("Unable to load the authorization definition files %s".formatted(definitionPaths), e);
		}
	}

	private List<String> definitionPaths() {
		List<String> paths = new ArrayList<>();
		if (parentPath != null) {
			paths.add(parentPath);
		}
		if (childPaths != null) {
			paths.addAll(childPaths);
		}
		return paths;
	}

	public void reloadRules() {
		loadRules();
		applicationContext.publishEvent(new AuthorizationReloadedEvent());
	}

	private AuthorizationDefinition readFiles(List<String> paths) {
		if (CollectionUtils.isEmpty(paths)) {
			return new AuthorizationDefinition();
		}

		Iterator<String> pathsIterator = paths.listIterator();
		String currentPath = pathsIterator.next();
		AuthorizationDefinitionAdapter authorizationDefinition;
		try {
			authorizationDefinition = mapper.readValue(getInputStream(currentPath), AuthorizationDefinitionAdapter.class);
			if (pathsIterator.hasNext()) {
				ObjectReader reader = mapper.readerForUpdating(authorizationDefinition);
				while (pathsIterator.hasNext()) {
					currentPath = pathsIterator.next();
					authorizationDefinition = reader.readValue(getInputStream(currentPath));
				}
			}
		} catch (Exception e) {
			throw new IllegalArgumentException("Unable to read the authorization definition file [%s]".formatted(currentPath), e);
		}
		authorizationDefinition.toRepositoryPolicies();
		return authorizationDefinition;
	}

	private InputStream getInputStream(String path) throws IOException {
		return resourceLoader.getResource(path).getInputStream();
	}
}
