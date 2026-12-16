// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

export { UaaProfile } from "./internal/components/UaaProfile.js";

export type {
	AuthContext,
	EditMode,
	EditModeSetting,
	IdpActionResult,
	IdpProvider,
	InputType,
	Option,
	OptionsLoader,
	ProfileConfig,
	ProfileContext,
	ProfileData,
	ProfileDataSource,
	ProfileField,
	ProfileMetadata,
	ProfileRole,
	ProfileSection,
	ProfileTab,
	ProviderSetting,
	SaveHandler,
	SectionDeepLink,
	SectionInApp,
	Validator,
	ValueSource,
	Visibility
} from "./internal/types.js";

export { idpActionReturnUrl } from "./internal/providers/actionResult.js";

export { userProfileSource } from "./internal/data/sources.js";
export type { UserProfileSourceOptions } from "./internal/data/sources.js";

export {
	BUILT_IN_IDS,
	EDIT_MODE,
	IDP_ACTION,
	IDP_ACTION_STATUS,
	INPUT_TYPE,
	PROVIDER_NAME
} from "./internal/constants.js";
export type { IdpActionStatus, ProviderName } from "./internal/constants.js";

export { PROFILE_KEYS } from "./internal/locale/keys.js";
