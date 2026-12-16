// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.introspection;

import java.util.Map;

import jakarta.inject.Inject;

import org.springframework.beans.BeansException;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

@Component
public class AuthorizationIntrospectionStartup {

	@Inject
	Environment environment;

	@EventListener
	public void initializeApplication(ContextRefreshedEvent event) {
		Map<RequestMappingInfo, HandlerMethod> existingEndpoints;
		try {
			existingEndpoints = event.getApplicationContext().getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class).getHandlerMethods();
		} catch (BeansException e) {
			return;
		}

		EndpointIntrospector endpointIntrospector = new EndpointIntrospector(environment, existingEndpoints);
		endpointIntrospector.process();
	}
}
