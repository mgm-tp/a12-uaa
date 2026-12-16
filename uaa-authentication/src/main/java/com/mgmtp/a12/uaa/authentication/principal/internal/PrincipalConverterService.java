// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;

import com.mgmtp.a12.uaa.authentication.principal.ExternalPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalConverter;

@Component
public class PrincipalConverterService {

	private static final String METHOD_NAME_CONVERTER = "convertPrincipal";
	private static final Logger LOGGER = LoggerFactory.getLogger(PrincipalConverterService.class);

	@Inject
	private List<PrincipalConverter<? extends UserDetails, ? extends ExternalPrincipal>> userConverters;

	public ExternalPrincipal convertPrincipal(UserDetails user) {
		LOGGER.debug("Using candidates [{}] for user external conversion", userConverters);
		Optional<PrincipalConverter<? extends UserDetails, ? extends ExternalPrincipal>> converterToUse =
			userConverters.stream()
				.filter(converter -> {
					Method method = findMethod(converter.getClass());
					Optional<Class<?>[]> matchedConverter = Optional.ofNullable(method)
						.map(Method::getParameterTypes)
						.filter(Objects::nonNull)
						.filter(parameters -> parameters.length == 1)
						.filter(parameters -> parameters[0].isAssignableFrom(user.getClass()));
					return matchedConverter.isPresent();
				})
				.findFirst();
		return converterToUse.map(convertor -> callConverter(convertor, user)).orElse(null);
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private ExternalPrincipal callConverter(PrincipalConverter converter, UserDetails payload) {
		LOGGER.debug("Using converter [{}] for user [{}] conversion", converter.getClass().getCanonicalName(), payload.getClass().getCanonicalName());
		return converter.convertPrincipal(payload);
	}

	private Method findMethod(Class<?> clazz) {
		Method[] declaredMethods = ReflectionUtils.getDeclaredMethods(clazz);
		for (Method method : declaredMethods) {
			if ((METHOD_NAME_CONVERTER.equals(method.getName())) && (!method.isSynthetic())) {
				return method;
			}
		}
		return null;
	}
}
