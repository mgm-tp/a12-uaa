// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;

import org.springframework.security.jackson.SecurityJacksonModules;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.principal.UAAJacksonModule;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Component
@ConditionalOnAuthentication({
	AuthenticationType.LOCAL,
	AuthenticationType.ACTIVE_DIRECTORY_LDAP,
	AuthenticationType.SAML,
	AuthenticationType.UAA_ACCESS_TOKEN
})
public class UAASpringJsonHandler implements JsonHandler {

	private ObjectMapper objectMapper;

	@Inject
	private List<UAAJacksonModule> uaaJacksonModules;

	@PostConstruct
	public void initialize() {
		ClassLoader loader = getClass().getClassLoader();

		BasicPolymorphicTypeValidator.Builder builder =
			BasicPolymorphicTypeValidator.builder();

		uaaJacksonModules.forEach(module ->
			module.configurePolymorphicTypeValidator(builder)
		);

		objectMapper = JsonMapper.builder()
			.addModules(SecurityJacksonModules.getModules(loader, builder))
			.addModules(uaaJacksonModules)
			.build();
	}

	@Override
	public String convertToJson(Object value) throws JacksonException {
		return objectMapper.writeValueAsString(value);
	}

	@Override
	public <T> T convertFromJson(String content, Class<T> valueType) throws JacksonException {
		return objectMapper.readValue(content, valueType);
	}

	@Override
	public JsonNode readTree(String jsonDocument) throws JacksonException {
		return objectMapper.readTree(jsonDocument);
	}
}