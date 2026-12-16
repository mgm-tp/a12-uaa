// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.expression.spel.support.StandardEvaluationContext;

import com.google.gson.Gson;
import com.mgmtp.a12.uaa.authorization.model.RepositoryPolicy;
import com.mgmtp.a12.uaa.authorization.security.RepositoryPolicyProcessor;

public class SpelRepositoryPolicyProcessor extends SpelGenericPolicyProcessor implements RepositoryPolicyProcessor {

	public SpelRepositoryPolicyProcessor(StandardEvaluationContext evaluationContext) {
		super(evaluationContext);
	}

	@Override
	public Set<String> executeRepositoryTemplate(RepositoryPolicy repositoryPolicy, Object resource) {
		Set<String> processedRepositoryTemplates = new LinkedHashSet<>();
		Set<String> stringTemplates = new LinkedHashSet<>();
		Set<Map<?,?>> jsonObjectTemplates = new LinkedHashSet<>();

		repositoryPolicy.getTemplates()
			.forEach(template -> {
				try {
					Optional.ofNullable(new Gson().fromJson(template, Map.class))
						.ifPresentOrElse(jsonObjectTemplates::add,
							() -> stringTemplates.add(template));
				} catch (Exception e) {
					stringTemplates.add(template);
				}
			});
		preloadData(repositoryPolicy, resource);

		Set<String> parsedStringTemplates = stringTemplates.stream()
			.map(template -> spelRuleExecutor.executeExpression(template, resource, String.class))
			.flatMap(Optional::stream)
			.collect(Collectors.toCollection(LinkedHashSet::new));
		Set<String> parsedJsonObjectTemplates = jsonObjectTemplates.stream()
			.map(template -> spelRuleExecutor.executeExpressionForJsonObject(template, resource))
			.flatMap(Optional::stream)
			.map((template) -> new Gson().toJson(template))
			.collect(Collectors.toSet());

		processedRepositoryTemplates.addAll(parsedStringTemplates);
		processedRepositoryTemplates.addAll(parsedJsonObjectTemplates);

		return processedRepositoryTemplates;

	}

}
