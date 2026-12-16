// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.schema.internal;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.mgmtp.a12.uaa.authorization.schema.internal.location.LocationDetails;
import com.mgmtp.a12.uaa.authorization.schema.internal.location.LocationProvider;
import com.networknt.schema.Error;
import com.networknt.schema.keyword.KeywordType;

import tools.jackson.databind.JsonNode;

public class ErrorMessageProducer {
	private static final String ERROR_PATTERN = "File: %s, Line: %s, Column: %s. Error: %s.";
	private final List<Error> messages;
	private final String fileName;

	public ErrorMessageProducer(List<Error> messages, JsonNode rootNode) {
		this.messages = messages;
		this.fileName = rootNode.get(SchemaValidator.FILENAME_FIELD).asString();
	}

	public List<String> generateMessages() {
		List<String> result = new ArrayList<>();
		messages.forEach(message -> {
			LocationDetails locationDetails = getLocationDetails(message);
			String error = createReadableMessage(message);
			result.add(ERROR_PATTERN.formatted(fileName, locationDetails.getStartLineNumber(), locationDetails.getStartColumnNumber(), error));
		});
		return result;
	}

	private LocationDetails getLocationDetails(Error message) {
		JsonNode node = message.getInstanceNode();
		if (node instanceof LocationProvider provider) {
			return provider.getLocationDetails();
		}
		return new LocationDetails(null, null);
	}

	private String createReadableMessage(Error error) {
		try {
			KeywordType type = KeywordType.fromValue(error.getKeyword());
			switch (type) {
			case ADDITIONAL_PROPERTIES -> {
				return new MessageFormat("Property [{0}] is not allowed")
					.format(error.getArguments());
			}
			case REQUIRED -> {
				return new MessageFormat("Missing required property [{0}]")
					.format(error.getArguments());
			}
			default -> {
				return getDefaultMessage(error.getMessage());
			}
			}
		} catch (IllegalArgumentException ex) {
			return getDefaultMessage(error.getMessage());
		}
	}

	private String getDefaultMessage(String message) {
		return StringUtils.substringAfter(message, ":").trim();
	}

}
