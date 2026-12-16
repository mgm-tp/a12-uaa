// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.schema.internal.collector;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import tools.jackson.databind.JsonNode;

/**
 * Collector for global references. Since json-schema-validator 3.0.0 removed the Collector interface,
 * this class now implements the collection logic directly.
 */
public class GlobalRefsCollector {

	private final Set<JsonNode> refs = new LinkedHashSet<>();

	@SuppressWarnings("unchecked")
	public void combine(Object object) {
		refs.addAll((Collection<? extends JsonNode>) object);
	}

	public Set<JsonNode> collect() {
		return refs;
	}
}
