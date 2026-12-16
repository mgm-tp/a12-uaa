// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

/**
 * Supports standard serialization and deserialization for any object
 */
@Component
public class StandardJsonHandler implements JsonHandler {
	private ObjectMapper objectMapper;

	public StandardJsonHandler() {
		objectMapper = JsonMapper.builder()
			.addModule(new SimpleModule())
			.configure(MapperFeature.DEFAULT_VIEW_INCLUSION, true).build();
	}

	public String convertToJson(Object value) throws JacksonException {
		return objectMapper.writeValueAsString(value);
	}

	public <T> T convertFromJson(String content, Class<T> valueType) throws JacksonException {
		return objectMapper.readValue(content, valueType);
	}

	public JsonNode readTree(String jsonDocument) throws JacksonException {
		return objectMapper.readTree(jsonDocument);
	}
}
