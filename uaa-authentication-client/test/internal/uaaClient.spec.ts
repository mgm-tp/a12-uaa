// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import sinon, { SinonSandbox } from "sinon";
import { expect } from "chai";

import {
	AuthenticationType,
	TokenManagement,
	UaaClient
} from "../../src/index.js";

import {
	oidcConfiguration,
	serverURLCommon,
	uaaClientConfigurationWithoutOverride,
	uaaClientOidcMissingRequiredProperties,
	uaaClientOidcSelfConfigure
} from "./authenticating/appSetup.js";

describe("Uaa Client - API", function () {
	let sandbox: SinonSandbox;

	beforeEach(function () {
		sandbox = sinon.createSandbox();

		UaaClient["_selfConfigure"] = undefined;
	});

	afterEach(function () {
		sandbox.restore();
	});

	it("Configure just oidc self configuration", function () {
		UaaClient.init(uaaClientOidcSelfConfigure);
		expect(UaaClient.getOidcConfiguration().redirect_uri).to.deep.equal(
			oidcConfiguration.redirect_uri
		);
		expect(
			UaaClient.getOidcConfiguration().post_logout_redirect_uri
		).to.deep.equal(oidcConfiguration.post_logout_redirect_uri);
		expect(UaaClient.getOidcConfiguration().client_id).to.deep.equal(
			oidcConfiguration.client_id
		);
		expect(UaaClient.getOidcConfiguration().logoutIdp).to.deep.equal(
			oidcConfiguration.logoutIdp
		);
	});

	it("Configure just self configuration", function () {
		UaaClient.init(uaaClientConfigurationWithoutOverride);
		expect(UaaClient.getLocalConfiguration().serverURL).to.deep.equal(
			serverURLCommon
		);
		expect(UaaClient.getLocalConfiguration().loginRelativeUrl).to.deep.equal(
			"user/local/login"
		);
		expect(UaaClient.getLocalConfiguration().tokenType).to.deep.equal(
			"wrong type"
		);

		expect(UaaClient.getSamlConfiguration().serverURL).to.deep.equal(
			serverURLCommon
		);
		expect(UaaClient.getSamlConfiguration().loginRelativeUrl).to.deep.equal(
			"wrong login"
		);
		expect(UaaClient.getSamlConfiguration().logoutMethod).to.deep.equal("POST");

		expect(
			TokenManagement.getInstance().getTokenConfiguration(
				AuthenticationType.LOCAL
			)?.authorizationHeaderName
		).to.deep.equal("Authorization");
	});

	it("Configure oidc with just overrideClientConfigures", async function () {
		await UaaClient.init(uaaClientOidcMissingRequiredProperties).catch(
			error => {
				expect(error.message).to.match(
					new RegExp(
						"Please declare all required configurations of OIDC: authority, redirect_uri, client_id"
					)
				);
			}
		);
	});
});
