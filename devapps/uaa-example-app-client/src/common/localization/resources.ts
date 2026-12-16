// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { LocalizationTreeMap } from "@com.mgmtp.a12.utils/utils-localization";

export const localeJsonResource: LocalizationTreeMap = {
  vi_VN: {
    label: "Ngôn ngữ",
    auth: {
      form: {
        title: "Đăng nhập",
        username: {
          label: "Tên đăng nhập",
          error: "Xin hãy điền tên đăng nhập",
        },
        password: {
          label: "Mật khẩu",
          error: "Xin hãy đi�?n mật khẩu",
          reset: {
            label: "Lấy lại mật khẩu",
          },
        },
        submit: {
          label: "Đăng nhập",
        },
      },
      error: {
        authenticationfailed:
          "Quá trình xác thực đã thất bại! Có thể sai ngư�?i dùng và /hoặc mật khẩu?",
        logoutfailed: "Bị lỗi trong quá trình đăng xuất",
      },
    },
    headerLabel: "Danh sách tất cả các công ty",
    versionLabel: "Phiên bản",
    logoutButtonLabel: "�?ăng xuất",
    loggedInAsLabel: "�?ăng nhập với tài khoản",
  },
  de_DE: {
    label: "Sprache",
    auth: {
      form: {
        title: "Anmelden",
        username: {
          label: "Benutzername",
          error: "Geben Sie bitte den Benutzernamen an",
        },
        password: {
          label: "Passwort",
          error: "Geben Sie bitte das Passwort an",
          reset: {
            label: "Passwort vergessen",
          },
        },
        submit: {
          label: "Anmelden",
        },
      },
      error: {
        authenticationfailed:
          "Authentifizierung ist fehlgeschlagen! Evtl. falsche Benutzer und/oder Passwort-Eingabe?",
        logoutfailed: "Abmeldung fehlgeschlagen!",
      },
    },
    headerLabel: "Alle Unternehmen auflisten",
    versionLabel: "Version",
    logoutButtonLabel: "Ausloggen",
    loggedInAsLabel: "Anmelden als",
  },
  en_US: {
    label: "Language",
    auth: {
      form: {
        title: "Login",
        username: {
          label: "Username",
          error: "Username is required",
        },
        password: {
          label: "Password",
          error: "Password is required",
          reset: {
            label: "Password forgotten",
          },
        },
        submit: {
          label: "Login",
        },
      },
      error: {
        authenticationfailed:
          "Authentication failed! Maybe wrong username password combination?",
        logoutfailed: "Logout failed",
      },
    },
    headerLabel: "List all companies",
    versionLabel: "Version",
    logoutButtonLabel: "Sign Out",
    loggedInAsLabel: "Sign In as",
  },
};
