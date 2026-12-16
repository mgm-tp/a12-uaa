// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { allCompletionFields } from "../uaaAuthorizationServerMain.js";

import { loadMetadata, resolveMetadataClass } from "./utils/utils.js";
import { JavaClassMetadata } from "./interfaces/metadata.js";

export const fieldsOfJavaResource: Set<string> = new Set();

export const resourcesMetadata: JavaClassMetadata[] = [];

export function preloadFieldsJava(): void {
	try {
		const metadataObject = loadMetadata();
		if (metadataObject === undefined) {
			return;
		}
		const principalPath = metadataObject.principal;
		const resourcePaths = metadataObject.resource;
		if (principalPath) {
			const principalMetadata = resolveMetadataClass(principalPath);

			// Get all fields of principal
			const fieldsOfPrincipal: Set<string> = new Set();
			Array.from(principalMetadata.fields).forEach(value => {
				fieldsOfJavaResource.add(value);
				fieldsOfPrincipal.add(value);
			});

			// Get all methods of principal
			const methodsOfPrincipal: Set<string> = new Set();
			Array.from(principalMetadata.methods).forEach(value =>
				methodsOfPrincipal.add(value)
			);

			allCompletionFields.push({
				name: principalMetadata.className || "",
				completionLabels: fieldsOfPrincipal
			});
		}
		if (resourcePaths) {
			resourcePaths.forEach(resourceJavaPath => {
				const fieldOfResource: Set<string> = new Set();
				const resourceJava = resolveMetadataClass(resourceJavaPath.path);
				Array.from(resourceJava.fields).forEach(value => {
					fieldsOfJavaResource.add(value);
					fieldOfResource.add(value);
				});
				const methodsOfResource: Set<string> = new Set();
				Array.from(resourceJava.methods).forEach(value =>
					methodsOfResource.add(value)
				);
				allCompletionFields.push({
					name: resourceJava.className || "",
					completionLabels: fieldOfResource
				});

				resourcesMetadata.push({
					className: resourceJava.className,
					classNamePosition: resourceJava.classNamePosition,
					fields: fieldOfResource,
					methods: methodsOfResource
				});
			});
		}
	} catch (err) {
		console.error(`Error during preload: ${err}`);
	}
}
