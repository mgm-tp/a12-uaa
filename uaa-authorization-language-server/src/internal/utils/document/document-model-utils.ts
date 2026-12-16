// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import type { DocumentModel } from "@com.mgmtp.a12.kernel/kernel-md-facade";
import { type ModelPath } from "@com.mgmtp.a12.base/base-model-api";

import { allDocumentModels } from "../../loadFieldsDocument.js";

export interface DocumentElementReference<
	Element extends DocumentModel.Element
> {
	readonly path: ModelPath;
	readonly element: Element;
}

export namespace DocumentModelUtils {
	export function filterChildElements<T extends DocumentModel.Element>(
		elementRef: DocumentElementReference<DocumentModel.Group>,
		predicate: (element: DocumentModel.Element) => element is T,
		ignore: (element: DocumentModel.Element) => boolean
		// options?: { traverseRepeatableGroups?: boolean }
	): DocumentElementReference<T>[] {
		// const traverseRepeatableGroups = options?.traverseRepeatableGroups ?? false;
		if (ignore(elementRef.element)) {
			return [];
		}
		const result: DocumentElementReference<T>[] = [];
		for (const element of elementRef.element.elements) {
			let isRepeatableMoreThan1 = false;
			if (element.type === "Group" && element.repeatability > 1) {
				isRepeatableMoreThan1 = true;
			}

			const nextPath: ModelPath = [
				...elementRef.path,
				isRepeatableMoreThan1
					? { elementName: element.name + "[]" }
					: { elementName: element.name }
			];

			// `modelAlias` was removed from kernel-md-facade's Group type in 31.0.0-pre.3
			// but is still emitted at runtime. Read it through a defensive cast until
			// the kernel API exposes it again or the language-server stops relying on it.
			const groupAlias = element.type === "Group"
				? (element as unknown as { modelAlias?: string }).modelAlias
				: undefined;
			if (element.type === "Group" && groupAlias) {
				const modelAlias = groupAlias;
				allDocumentModels.forEach(document => {
					if (document.header.id && document.header.id === modelAlias) {
						result.push(
							...filterChildElements(
								{
									element: document.content.modelRoot
										.elements[0] as DocumentModel.Group,
									path: nextPath
								},
								predicate,
								ignore
							)
						);
					}
				});
			}
			if (predicate(element)) {
				result.push({ element, path: nextPath });
			}

			if (element.type === "Field") {
				continue;
			}

			// if (element.repeatability == 1 || (element.repeatability > 1 && traverseRepeatableGroups)) {
			result.push(
				...filterChildElements({ element, path: nextPath }, predicate, ignore)
			);
			// }
		}

		return result;
	}
}
