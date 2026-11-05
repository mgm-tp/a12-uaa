/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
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
