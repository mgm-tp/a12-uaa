// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.schema.internal.validator;

import com.networknt.schema.Schema;
import com.networknt.schema.SchemaContext;
import com.networknt.schema.SchemaException;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.keyword.AbstractKeyword;
import com.networknt.schema.keyword.KeywordValidator;

import tools.jackson.databind.JsonNode;

public class RefInKeyword extends AbstractKeyword {

	public RefInKeyword() {
		super("$uaa-ref-in");
	}

	@Override
	public KeywordValidator newValidator(SchemaLocation schemaLocation, JsonNode schemaNode, Schema parentSchema,
		SchemaContext schemaContext) throws SchemaException {
		return new UaaRefInValidator(this, schemaNode, schemaLocation, parentSchema, schemaContext);
	}

}
