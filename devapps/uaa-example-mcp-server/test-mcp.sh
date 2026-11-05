#!/usr/bin/env bash
# End-to-end test for the demo MCP server (A12UAA-2800).
# Usage: bash test-mcp.sh [username] [password]
set -euo pipefail

KC=${KC:-http://localhost:9090}
REALM=${REALM:-UAARealm}
MCP=${MCP:-http://localhost:8090/mcp}
META=${META:-http://localhost:8090/.well-known/oauth-protected-resource}
CLIENT=${CLIENT:-mcp-demo-client}
USER=${1:-jerry}
PASS=${2:-jerry}
ACCEPT='application/json, text/event-stream'

echo "### 1) Discovery challenge (no token)"
curl -s -i -m 5 "$MCP" | grep -i 'www-authenticate' || echo "  (no challenge header!)"

echo
echo "### 2) Protected-resource metadata"
curl -s -m 5 "$META" | jq '{resource, authorization_servers, scopes_supported, bearer_methods_supported}'

echo
echo "### 3) Get access token for $USER via $CLIENT"
TOKEN=$(curl -s -X POST "$KC/realms/$REALM/protocol/openid-connect/token" \
  -d grant_type=password -d client_id="$CLIENT" \
  -d username="$USER" -d password="$PASS" -d scope=openid | jq -r '.access_token // empty')
if [ -z "$TOKEN" ]; then
  echo "  TOKEN FAILED - check user/password or client config"; exit 1
fi
echo "  token acquired."
echo "  raw access token:"
echo "  $TOKEN"
echo "  claims:"
# decode JWT payload (2nd segment); pad base64url then pretty-print aud/azp/iss/user
printf '%s' "$TOKEN" | cut -d. -f2 | tr '_-' '/+' | \
  awk '{ while (length($0)%4) $0=$0"="; print }' | base64 -d 2>/dev/null | \
  jq '{aud, azp, iss, preferred_username}'

AUTH=(-H "Authorization: Bearer $TOKEN")

echo
echo "### 4) MCP initialize"
SID=$(curl -s -D - -o /dev/null -m 8 -X POST "$MCP" "${AUTH[@]}" \
  -H "Content-Type: application/json" -H "Accept: $ACCEPT" \
  -d '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"test-mcp.sh","version":"1.0"}}}' \
  | grep -i 'mcp-session-id' | tr -d '\r' | awk '{print $2}')
echo "  session=$SID"

curl -s -o /dev/null -m 8 -X POST "$MCP" "${AUTH[@]}" -H "Mcp-Session-Id: $SID" \
  -H "Content-Type: application/json" -H "Accept: $ACCEPT" \
  -d '{"jsonrpc":"2.0","method":"notifications/initialized"}'

echo
echo "### 5) tools/list"
curl -s -m 8 -X POST "$MCP" "${AUTH[@]}" -H "Mcp-Session-Id: $SID" \
  -H "Content-Type: application/json" -H "Accept: $ACCEPT" \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/list"}' | sed -n 's/^data://p' | jq '.result.tools[] | {name, description}'

echo
echo "### 6) tools/call whoami"
curl -s -m 8 -X POST "$MCP" "${AUTH[@]}" -H "Mcp-Session-Id: $SID" \
  -H "Content-Type: application/json" -H "Accept: $ACCEPT" \
  -d '{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"whoami","arguments":{}}}' | sed -n 's/^data://p' | jq '.result'

echo
echo "### done"
