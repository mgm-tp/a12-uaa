// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

const BASE_TYPE = {
	NAME: "name",
	DESCRIPTION: "description"
} as const;

export const PROPERTY_REFS = {
	POLICY_REFS: "policy-refs",
	REPOSITORY_REFS: "repository-refs",
	RIGHTS_REFS: "rights-refs"
} as const;

export const AUTHORIZATION_TYPE = {
	...BASE_TYPE,
	POLICES: "policies",
	REPOSITORY_POLICIES: "repositoryPolicies",
	PERMISSIONS: "permissions",
	PROPERTY_RIGHTS: "propertyRights",
	PROPERTY_PERMISSIONS: "propertyPermissions"
} as const;

export const POLICY_TYPE = {
	...BASE_TYPE,
	TARGET: "target",
	DATA_PRELOAD: "dataPreload",
	RULES: "rules",
	TYPE: "type"
};

export const REPOSITORY_TYPE = {
	...BASE_TYPE,
	TARGET: "target",
	DATA_PRELOAD: "dataPreload",
	TEMPLATES: "templates"
};

export const PROPERTY_RIGHT_TYPE = {
	...BASE_TYPE,
	RIGHTS: "rights"
};
