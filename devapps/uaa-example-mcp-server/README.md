# uaa-example-mcp-server (demo)

A standalone, demo-quality MCP server that is protected as a **UAA OAuth2 resource server** with the
OAuth discovery layer enabled (Jira A12-19103 / A12UAA-2800). It exists to test the discovery feature
end to end with a **real MCP client** (MCP Inspector, Claude Desktop, Cursor).

It is **not** the product MCP server (A12-18503). The tools here are demo tools; one proxies the
existing `uaa-example-app` REST API.

## What it demonstrates

```
MCP client ──(no token)──▶ /mcp ──▶ 401 WWW-Authenticate: Bearer resource_metadata="…"
           ──▶ GET /.well-known/oauth-protected-resource (RFC 9728)
           ──▶ Keycloak sign-in (Authorization Code + PKCE)
           ──▶ token ──▶ /mcp tools/call ──▶ runs as the signed-in user
```

Tools:
- `whoami` — echoes the caller's JWT claims (sub/iss/aud/preferred_username/authorities).
- `list_companies` — calls `uaa-example-app` `GET /loadAllCompanies`, forwarding the caller's own
  bearer token (downstream authorization runs as that same user).

## Prerequisites

- Keycloak + `uaa-example-app` running (see `devapps/deployment/docker-compose.yml`):
  `cd devapps/deployment && docker-compose up -d keycloak uaa-server`
  Keycloak: http://localhost:9090 (realm `UAARealm`), example-app: http://localhost:8080.

## Run

```bash
./gradlew :devapps:uaa-example-mcp-server:bootRun
# server on http://localhost:8090, MCP endpoint at /mcp
```

## Verify the discovery handshake (no MCP client needed)

```bash
curl -i http://localhost:8090/mcp                    # 401 + WWW-Authenticate: ... resource_metadata="…"
curl -s http://localhost:8090/.well-known/oauth-protected-resource | jq
curl -s http://localhost:9090/realms/UAARealm/.well-known/openid-configuration | jq '{issuer,authorization_endpoint,token_endpoint}'
```

## Connect a real MCP client (MCP Inspector)

```bash
npx @modelcontextprotocol/inspector
```
- Transport: **Streamable HTTP**
- URL: `http://localhost:8090/mcp`
- Auth: either paste `Authorization: Bearer <token>` in the sidebar, or let the Inspector run the
  OAuth flow (it will follow the discovery metadata to Keycloak).

## Keycloak client registration — both FR-5 paths are preconfigured

`UAARealm.json` (auto-imported on Keycloak startup) ships **both** registration paths from
A12-19103 FR-5, so no manual Keycloak UI steps are needed for the demo:

### A. Static (admin-provisioned) client — `mcp-demo-client`
A public PKCE client already in the realm:
- `publicClient=true`, Standard flow + Direct Access Grants on, PKCE **S256**.
- Loopback redirect URIs: `http://localhost:*`, `http://127.0.0.1:*` (Inspector/desktop callbacks).
  The trailing `*` matches any port and path, so a real callback like `http://127.0.0.1:33418/callback`
  is accepted; patterns with the wildcard before the path (`http://127.0.0.1:*/*`) are not.
- Audience mapper injecting `aud=http://localhost:8090` (the `oauth-discovery.resource`), so RFC 8707
  audience validation passes.

Use `mcp-demo-client` as the client id in MCP Inspector's OAuth settings.

Quick token without the browser flow (direct grant, for pasting into Inspector's Authorization header):
```bash
curl -s -X POST http://localhost:9090/realms/UAARealm/protocol/openid-connect/token \
  -d grant_type=password -d client_id=mcp-demo-client \
  -d username=<user> -d password=<pass> -d scope=openid | jq -r .access_token
```

### B. Dynamic Client Registration (RFC 7591) — enabled for localhost
Anonymous DCR is allowed from `localhost`/`127.0.0.1` (realm Trusted-Hosts policy). An MCP client
that supports DCR can self-register with only the server URL — no preexisting client id:
```bash
curl -s -X POST http://localhost:9090/realms/UAARealm/clients-registrations/openid-connect \
  -H 'Content-Type: application/json' \
  -d '{"client_name":"my-mcp-client","redirect_uris":["http://127.0.0.1:33418/callback"],"token_endpoint_auth_method":"none","grant_types":["authorization_code"]}' | jq
```
> DCR here is opened anonymously for LOCAL DEMO convenience. Do not copy this to a real deployment —
> gate DCR with initial access tokens there.

## Notes / limitations

- Spring AI MCP server is a **milestone** dependency (`2.0.0-M6`) — this module adds the Spring
  milestone repository in its `build.gradle`.
- The MCP endpoint path defaults to `/mcp` (Spring AI). Adjust the curl/inspector URL if a
  different Spring AI version changes the default.
- Since there is no product MCP server behind UAA yet (A12-18503), this demo provides the tools
  itself; it proves the discovery + auth handshake and per-user tool execution.
