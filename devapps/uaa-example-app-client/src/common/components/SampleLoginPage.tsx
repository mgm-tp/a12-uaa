// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
  LoginPage,
  UaaClient,
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import { Button } from "@com.mgmtp.a12.widgets/widgets-core";
import { LocaleSelect } from "../localization/LocaleSelect.js";
import { generateNonce } from "../uaa/nonce.js";

function getLoginInfo(): { username: string; password: string } {
  const username = (document.getElementById("username") as HTMLInputElement)
    .value;
  const password = (document.getElementById("password") as HTMLInputElement)
    .value;
  return { username, password };
}

const loginLdap = () => {
  const { username, password } = getLoginInfo();
  UaaClient.getLdapClient().login(username, password);
};

export const SampleLoginPage = () => {
  return (
    <LoginPage
      logoURL="/images/a12_bap_logo_flat.svg"
      imageURL="/images/login_bg.jpg"
      uaaClient={UaaClient.getLocalClient()}
      additionalFormItems={[<LocaleSelect key="locale-select" />]}
      additionalFooterItems={[
        <Button
          key={"oidc-button-login"}
          primary
          block
          onClick={() => {
            UaaClient.getOidcClient().login({ nonce: generateNonce() });
          }}
        >
          Oauth2/OpenIdConnect
        </Button>,
        <Button
          key={"ldap-button-login"}
          primary
          block
          onClick={() => {
            loginLdap();
          }}
        >
          LDAP
        </Button>,
        <Button
          key={"saml-button-login"}
          primary
          block
          onClick={() => {
            UaaClient.getSamlClient().login();
          }}
        >
          SAML
        </Button>,
      ]}
    />
  );
};
