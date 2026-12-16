// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.schema.internal.location;

import java.util.Objects;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.BooleanNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.NullNode;
import tools.jackson.databind.node.NumericNode;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.node.StringNode;

public class LocationJsonNodeFactory extends JsonNodeFactory {
	private final JsonParser jsonParser;

	public LocationJsonNodeFactory(JsonParser jsonParser) {
		super();
		this.jsonParser = jsonParser;
	}

	@Override
	public ArrayNode arrayNode() {
		return new LocationArrayNode(this, jsonParser.currentTokenLocation(), jsonParser.currentLocation());
	}

	@Override
	public BooleanNode booleanNode(boolean v) {
		return new LocationBooleanNode(v, jsonParser.currentTokenLocation(), jsonParser.currentLocation());
	}

	@Override
	public NumericNode numberNode(int v) {
		return new LocationIntNode(v, jsonParser.currentTokenLocation(), jsonParser.currentLocation());
	}

	@Override
	public NullNode nullNode() {
		return new LocationNullNode(jsonParser.currentTokenLocation(), jsonParser.currentLocation());
	}

	@Override
	public ObjectNode objectNode() {
		return new LocationObjectNode(this, jsonParser.currentTokenLocation(), jsonParser.currentLocation());
	}

	@Override
	public StringNode stringNode(String text) {
		return Objects.nonNull(text) ? new LocationStringNode(text, jsonParser.currentTokenLocation(), jsonParser.currentLocation()) : null;
	}
}
