// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { ChangeEvent, useState } from "react";

import { TextField } from "@com.mgmtp.a12.widgets/widgets-core";
import {
  BUILT_IN_IDS,
  EDIT_MODE,
  IDP_ACTION,
  INPUT_TYPE,
  ProfileConfig,
  ProfileData,
  ProfileRole,
  userProfileSource,
} from "@com.mgmtp.a12.uaa/uaa-profile-client";

import { PatScreen } from "./PatScreen.js";

/** What this demo adds on top of the UAA user: work data from a (fake) HR service. */
interface DemoProfileData extends ProfileData {
  readonly work?: {
    readonly department?: string;
    readonly phone?: string;
    readonly address?: string;
    readonly startDate?: string;
    readonly workMode?: string;
    readonly languages?: readonly string[];
  };
}

/*
 * The example server has no profile API, so a tiny fake one keeps saved changes in the session storage. A real project
 * calls its own backend here.
 */
const STORAGE_KEY = "uaa-example-profile";

type Stored = Partial<Record<string, unknown>>;

const readStored = (): Stored => {
  try {
    return JSON.parse(sessionStorage.getItem(STORAGE_KEY) ?? "{}") as Stored;
  } catch {
    return {};
  }
};

const delay = (ms: number) => new Promise(resolve => setTimeout(resolve, ms));

const fakeApi = {
  load: async (): Promise<Partial<DemoProfileData>> => {
    await delay(150);
    const { department, phone, address, startDate, workMode, languages, ...personal } =
      readStored();
    return {
      ...personal,
      work: {
        department: (department as string | undefined) ?? "claims",
        phone: phone as string | undefined,
        address: address as string | undefined,
        startDate: (startDate as string | undefined) ?? "2021-04-01",
        workMode: (workMode as string | undefined) ?? "hybrid",
        languages: (languages as string[] | undefined) ?? ["en"],
      },
    };
  },
  save: async (changes: Readonly<Record<string, unknown>>): Promise<void> => {
    await delay(400);
    sessionStorage.setItem(
      STORAGE_KEY,
      JSON.stringify({ ...readStored(), ...changes }),
    );
  },
};

const DEPARTMENTS = [
  { value: "claims", label: "Claims" },
  { value: "underwriting", label: "Underwriting" },
  { value: "it", label: "IT" },
];

const WORK_MODES = [
  { value: "office", label: "Office" },
  { value: "hybrid", label: "Hybrid" },
  { value: "remote", label: "Remote" },
];

const LANGUAGES = [
  { value: "en", label: "English" },
  { value: "de", label: "German" },
  { value: "cs", label: "Czech" },
  { value: "vi", label: "Vietnamese" },
];

const roleNames = (value: unknown) =>
  ((value as readonly ProfileRole[] | undefined) ?? []).map(role => role.name).join(", ");

const rolesComponent = ({ value }: { readonly value: unknown }) => (
  <i>{roleNames(value)}</i>
);

/*
 * A field with a structured value needs its own editor: the built-in inputs edit text. This one edits the role names
 * as comma-separated text and keeps the role objects. The draft holds the parsed roles, not the text, so the editor
 * keeps the text itself: rebuilt from the roles, the input would drop a trailing comma while typing.
 */
const RolesEditor = ({
  value,
  setDraftValue,
}: {
  readonly value: unknown;
  readonly setDraftValue: (value: unknown) => void;
}) => {
  const [text, setText] = useState(() => roleNames(value));
  const roles = (value as readonly ProfileRole[] | undefined) ?? [];
  return (
    <TextField
      label="Roles"
      hideLabel
      value={text}
      onChange={(event: ChangeEvent<HTMLInputElement>) => {
        setText(event.target.value);
        setDraftValue(
          event.target.value
            .split(",")
            .map(name => name.trim())
            .filter(Boolean)
            .map(name => roles.find(role => role.name === name) ?? { name }),
        );
      }}
    />
  );
};

/**
 * The settings screen of the example app is one UaaProfile: the built-in Profile tab, plus the personal access token
 * screen registered as a project tab.
 */
export const profileConfig: ProfileConfig<DemoProfileData> = {
  // the userProfile endpoint (user, roles, metadata), plus the work data of a fake HR service
  dataSource: {
    load: async (ctx, signal) => {
      const [user, hr] = await Promise.all([
        userProfileSource().load(ctx, signal),
        fakeApi.load(),
      ]);
      return { ...user, ...hr };
    },
  },
  // the edit mode of the info section comes from the server: mgmtp.a12.uaa.authentication.profile.edit-mode.*
  tabs: [
    // icons by name of the widgets Icon
    { id: BUILT_IN_IDS.tab.PROFILE, icon: "person" },
    {
      id: "pat",
      label: "Personal access tokens",
      icon: "key",
      order: 200,
      component: PatScreen,
    },
  ],
  sections: [
    {
      id: BUILT_IN_IDS.section.INFO,
      icon: "badge",
      // the roles come from the server and only show the custom editor: they are not saved, the reload restores them
      inApp: { onSave: ({ roles, ...changes }) => fakeApi.save(changes) },
    },
    {
      // project data: in-app on every auth type, OAUTH2 included, because it has inApp.onSave
      id: "work",
      label: "Work",
      icon: "work",
      order: 150,
      inApp: { onSave: changes => fakeApi.save(changes) },
    },
    {
      // an IDP action without code of its own: the deep-link button runs it
      id: "twoFactor",
      label: "Two-factor authentication",
      description: "Protect your account with an authenticator app.",
      order: 300,
      editMode: EDIT_MODE.DEEP_LINK,
      deepLink: { action: IDP_ACTION.CONFIGURE_TOTP, actionButtonLabel: "Set up" },
      visible: ctx => ctx.idp.supportsAction(IDP_ACTION.CONFIGURE_TOTP),
    },
  ],
  fields: [
    { key: "firstName", editable: true },
    { key: "lastName", editable: true },
    {
      key: "email",
      editable: true,
      validate: value =>
        String(value ?? "").includes("@")
          ? undefined
          : "Enter a valid email address",
      order: 250
    },
    {
      key: "department",
      section: "work",
      label: "Department",
      value: "work.department",
      input: INPUT_TYPE.SELECT,
      editable: true,
      options: async () => {
        await delay(200);
        return DEPARTMENTS;
      },
    },
    {
      key: "phone",
      section: "work",
      label: "Phone",
      value: "work.phone",
      input: INPUT_TYPE.TEL,
      editable: true,
    },
    {
      key: "roles",
      section: "info",
      label: "Roles",
      value: "roles",
      editable: false,
      readModeComponent: rolesComponent,
      editModeComponent: RolesEditor,
      order: 450,
      visible: false
    },
    {
      key: "startDate",
      section: "work",
      label: "Start date",
      value: "work.startDate",
      input: INPUT_TYPE.DATE,
      editable: true
    },
    {
      // static options also give the label in read mode
      key: "workMode",
      section: "work",
      label: "Work mode",
      value: "work.workMode",
      input: INPUT_TYPE.RADIO,
      options: WORK_MODES,
      editable: true,
    },
    {
      // the value is an array of the picked option values, saved in the order of the options
      key: "languages",
      section: "work",
      label: "Languages",
      value: "work.languages",
      input: INPUT_TYPE.CHECKBOX_GROUP,
      options: LANGUAGES,
      editable: true,
      validate: value =>
        Array.isArray(value) && value.length > 0
          ? undefined
          : "Pick at least one language",
    },
  ],
};
