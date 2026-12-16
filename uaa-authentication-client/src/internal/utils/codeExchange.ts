// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

/**
 * @param buffer
 */

export type CodeExchange = {
	state: string;
	code_v: string;
	code_c: string;
};

export function base64Encode(buffer: Uint8Array): string {
	return window
		.btoa(String.fromCharCode(...buffer))
		.replace(/\+/g, "-")
		.replace(/\//g, "_")
		.replace(/[=]/g, "");
}

/**
 * @param buffer
 */
export async function sha256(buffer: string): Promise<Uint8Array> {
	const textEncoded = new TextEncoder().encode(buffer);
	if (window.crypto.subtle !== undefined) {
		return new Uint8Array(
			await window.crypto.subtle.digest("SHA-256", textEncoded)
		);
	}
	throw Error("Crypto.subtle is available only in secure contexts (HTTPS).");
}

export async function generateCodeExchange(): Promise<CodeExchange> {
	// create random code_v
	const code_v = base64Encode(
		window.crypto.getRandomValues(new Uint8Array(32))
	);
	// create random state
	const state = base64Encode(window.crypto.getRandomValues(new Uint8Array(32)));
	// create code_c
	const code_c = base64Encode(await sha256(code_v));

	return {
		state,
		code_v,
		code_c
	};
}
