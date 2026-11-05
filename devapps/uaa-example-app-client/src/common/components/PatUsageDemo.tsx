/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
import * as React from "react";
import {
  BaseColumnType,
  Button,
  ButtonGroup,
  ContentBox,
  ContentBoxElements,
  LayoutGrid,
  MessageBox,
  Table,
  TextField,
  Typography,
} from "@com.mgmtp.a12.widgets/widgets-core";
import { DEVAPPS_CONFIGURATION } from "../uaaConfiguration.js";

/** Whitelisted in the `pat` server profile and guarded by `hasUAAPermission('Load company')`. */
const WHITELISTED_ENDPOINT = "/loadAllCompanies";

type CompanyRow = {
  id: string;
  name: string;
  countryCode: string;
  taxNumber: string;
};

/** The company table of the data screen minus its edit column — the response is the same payload. */
const COLUMNS: BaseColumnType<CompanyRow>[] = [
  { label: "ID", dataKey: "id" },
  { label: "Name", dataKey: "name" },
  { label: "Country code", dataKey: "countryCode" },
  { label: "Tax number", dataKey: "taxNumber" },
];

/**
 * Keeps the response inside the viewport instead of letting a few hundred companies push the whole page down: the table
 * scrolls in its own box, the screen around it does not.
 */
const RESULT_VIEWPORT: React.CSSProperties = {
  maxHeight: "40vh",
  overflow: "auto",
};

/** Sets the demo apart from the token management above it and gives its content room on every side. */
const BOX_MARGIN: React.CSSProperties = { marginTop: "32px" };
const BOX_PADDING = "24px";
const BOX_HEADING_STYLE: React.CSSProperties = {
  paddingLeft: BOX_PADDING,
  paddingRight: BOX_PADDING,
};

/** A token is roughly 60 characters — wider than that the field only stretches across the screen for nothing. */
const TOKEN_FIELD_WIDTH: React.CSSProperties = { maxWidth: "600px" };

/** One full-width row — the layout widgets are what produce the spacing between the blocks below. */
const FullRow = ({ children }: { children: React.ReactNode }) => (
  <LayoutGrid.Row>
    <LayoutGrid.Column size={{ lg: 12 }}>{children}</LayoutGrid.Column>
  </LayoutGrid.Row>
);

/**
 * Shows what a personal access token is actually *for*: calling the server without a browser session.
 *
 * Deliberately a plain `fetch` instead of the UAA connector — the connector would attach the logged-in user's session,
 * which would prove nothing. Sending only `Authorization: PAT <token>` is exactly what a CI job or a script does.
 */
export const PatUsageDemo = () => {
  const [token, setToken] = React.useState("");
  const [outcome, setOutcome] = React.useState<string | undefined>(undefined);
  const [companies, setCompanies] = React.useState<CompanyRow[] | undefined>(
    undefined,
  );
  const [failure, setFailure] = React.useState<string | undefined>(undefined);

  const callEndpoint = () => {
    setOutcome(undefined);
    setCompanies(undefined);
    setFailure(undefined);
    fetch(`${DEVAPPS_CONFIGURATION.serverUrl}${WHITELISTED_ENDPOINT}`, {
      method: "GET",
      headers: { Authorization: `PAT ${token}` },
    })
      .then(async (response) => {
        const body = await response.text();
        if (!response.ok) {
          // 401 here is the interesting case: revoked, expired or wrong token, all indistinguishable on purpose
          setFailure(`${response.status} ${response.statusText} ${body}`);
          return;
        }
        const rows = parseCompanies(body);
        setCompanies(rows);
        setOutcome(
          rows === undefined
            ? `${response.status} ${body}`
            : `${response.status} OK — ${rows.length} companies`,
        );
      })
      .catch((caught: unknown) =>
        setFailure(caught instanceof Error ? caught.message : String(caught)),
      );
  };

  return (
    <ContentBox
      style={BOX_MARGIN}
      padding={BOX_PADDING}
      heading={
        <ContentBoxElements.Heading style={BOX_HEADING_STYLE}>
          <ContentBoxElements.Title text="Use a token" />
        </ContentBoxElements.Heading>
      }
    >
      <LayoutGrid.Grid>
      <FullRow>
        <Typography.Body>
          Sends <code>Authorization: PAT &lt;token&gt;</code> to{" "}
          <code>{WHITELISTED_ENDPOINT}</code> with no session cookie involved.
        </Typography.Body>
      </FullRow>
      <FullRow>
        <div style={TOKEN_FIELD_WIDTH}>
          <TextField
            id="pat-demo-token"
            label="Token"
            value={token}
            placeholder="uaapat_..."
            onChange={(event) => setToken(event.target.value)}
          />
        </div>
      </FullRow>
      <FullRow>
        <ButtonGroup>
          <Button primary disabled={token.trim() === ""} onClick={callEndpoint}>
            Call {WHITELISTED_ENDPOINT}
          </Button>
        </ButtonGroup>
      </FullRow>
      {outcome !== undefined && (
        <FullRow>
          <MessageBox variant="success" label={outcome} />
        </FullRow>
      )}
      {companies !== undefined && (
        <FullRow>
          <div style={RESULT_VIEWPORT}>
            <Table<CompanyRow>
              columns={COLUMNS}
              data={companies}
              rowKey={({ row }) => row.id}
            />
          </div>
        </FullRow>
      )}
      {failure !== undefined && (
        <FullRow>
          <MessageBox variant="error" label={failure} />
        </FullRow>
      )}
      </LayoutGrid.Grid>
    </ContentBox>
  );
};

/**
 * Turns the response body into table rows, or `undefined` when it is not the company list — a project could whitelist
 * a different endpoint here, and then showing the raw body is the honest answer.
 */
function parseCompanies(body: string): CompanyRow[] | undefined {
  try {
    const parsed: unknown = JSON.parse(body);
    return Array.isArray(parsed) ? (parsed as CompanyRow[]) : undefined;
  } catch {
    return undefined;
  }
}
