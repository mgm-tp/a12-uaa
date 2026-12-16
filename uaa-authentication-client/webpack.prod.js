// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import * as Path from "path";

export default {
	target: "web",
	mode: "production",
	context: Path.join(import.meta.dirname),
	entry: Path.resolve(
		import.meta.dirname,
		"src/internal/silent_renew/index.js"
	),
	output: {
		path: Path.join(import.meta.dirname, "resources"),
		filename: "silent_renew.js"
	}
};
