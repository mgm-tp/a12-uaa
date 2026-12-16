// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.property.internal;

import java.util.Collection;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Converts property path from JAVERS notation to UAA notation.
 */
public class UaaNotationConverter {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(UaaNotationConverter.class);

	private static Pattern COLLECTION_PATTERN = Pattern.compile("(/[^/]+/)");
	private static Pattern COLLECTION_INDEXED_PROPERTY_PATTERN = Pattern.compile("\\/\\d+\\.");
	private static Pattern COLLECTION_KEY_PROPERTY_PATTERN = Pattern.compile("(\\/[^\\/]+\\.)");
	private static String ARRAY = "[].";

	public static Set<String> convertToUaaNotation(Collection<String> javersNotation) {
		return javersNotation.stream()
			.map(UaaNotationConverter::convertToUaaNotation)
			.collect(Collectors.toSet());

	}

	private static String convertToUaaNotation(String javersNotation) {
		String uaaNotation = COLLECTION_PATTERN.matcher(javersNotation).replaceAll(ARRAY);
		uaaNotation = COLLECTION_INDEXED_PROPERTY_PATTERN.matcher(uaaNotation).replaceAll(ARRAY);
		uaaNotation = COLLECTION_KEY_PROPERTY_PATTERN.matcher(uaaNotation).replaceAll(ARRAY);
		LOGGER.debug("Converted JAVERS notation [{}] to [{}]", javersNotation, uaaNotation);
		return uaaNotation;

	}

}
