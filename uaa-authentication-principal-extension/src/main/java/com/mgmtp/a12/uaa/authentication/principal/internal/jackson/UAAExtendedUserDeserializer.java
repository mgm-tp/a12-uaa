// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal.jackson;

import java.beans.PropertyDescriptor;
import java.util.Arrays;
import java.util.Set;

import org.apache.commons.beanutils.PropertyUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalFactory;
import com.mgmtp.a12.uaa.authentication.principal.Role;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.ObjectReadContext;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.node.MissingNode;

public class UAAExtendedUserDeserializer extends ValueDeserializer<AbstractExtendedPrincipal<?>> {

	private static final Logger LOGGER = LoggerFactory.getLogger(UAAExtendedUserDeserializer.class);

	@Override
	public AbstractExtendedPrincipal<?> deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
		PrincipalFactory userFactory = ApplicationContextProvider.getPrincipalFactory();
		ObjectReadContext rc = p.objectReadContext();
		if (rc == null) {
			rc = ctxt;
		}
		JsonNode jsonNode = rc.readTree(p);
		JsonNode authoritiesNode = readJsonNode(jsonNode, "authorities");
		Set<? extends Role> authorities = authoritiesNode.isMissingNode()
			? Set.of()
			: rc.readValue(authoritiesNode.traverse(rc), new TypeReference<Set<Role>>() {
			});
		JsonNode extendedDataNode = readJsonNode(jsonNode, "extendedPrincipalData");
		Object extendedData = extendedDataNode.isMissingNode()
			? null
			: rc.readValue(extendedDataNode.traverse(rc), Object.class);
		JsonNode password = readJsonNode(jsonNode, "password");
		AbstractExtendedPrincipal<?> userObject =
			userFactory.createPrincipal(readJsonNode(jsonNode, "username").asString(), password.asString(), authorities, extendedData);
		return populateObject(userObject, jsonNode, rc);
	}

	private AbstractExtendedPrincipal<?> populateObject(AbstractExtendedPrincipal<?> user, JsonNode jsonNode, ObjectReadContext rc) {
		PropertyDescriptor[] propertyDescriptors = PropertyUtils.getPropertyDescriptors(user);
		Arrays.stream(propertyDescriptors)
			.filter(descriptor -> PropertyUtils.isWriteable(user, descriptor.getName()))
			.forEach(descriptor -> {
				JsonNode valueNode = readJsonNode(jsonNode, descriptor.getName());
				if (valueNode.isMissingNode()) {
					return;
				}
				try {
					Object convertValue = rc.readValue(valueNode.traverse(rc), descriptor.getPropertyType());
					PropertyUtils.setSimpleProperty(user, descriptor.getName(), convertValue);
				} catch (Exception e) {
					LOGGER.warn("Unable to set user property [{}]", descriptor.getName());
				}
			});
		return user;
	}

	private JsonNode readJsonNode(JsonNode jsonNode, String field) {
		return jsonNode.has(field) ? jsonNode.get(field) : MissingNode.getInstance();
	}

}
