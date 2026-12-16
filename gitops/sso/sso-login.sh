#!/bin/bash
# Gitea 계정으로 ArgoCD 또는 Tekton Dashboard에 로그인하고, 받은 쿠키를 파일에 저장한다(30편)
# 사용: ./sso/sso-login.sh <Gitea 사용자> <로그인 시작 주소> <쿠키 파일>
#   비밀번호는 .secrets/gitea-<사용자> 에서 읽는다
# 브라우저에서 로그인하는 과정(Gitea 로그인 화면, 권한 승인 화면)을 curl로 그대로 따라간다
set -eu
U=$1; START=$2; J=$3
DIR=$(cd "$(dirname "$0")/.." && pwd)
CURL=(curl -s --cacert "$DIR/certs/ca.crt"
  --resolve gitea.gitops.test:8443:127.0.0.1
  --resolve argocd.gitops.test:8443:127.0.0.1
  --resolve tekton.gitops.test:8443:127.0.0.1
  -c "$J" -b "$J")
G=https://gitea.gitops.test:8443
rm -f "$J"

# 1) 로그인 시작 주소는 Gitea의 authorize 주소로 보낸다
AUTH=$("${CURL[@]}" -o /dev/null -w '%{redirect_url}' "$START")
echo "1 이동 -> ${AUTH%%\?*}"

# 2) Gitea 로그인 화면에 사용자 이름과 비밀번호를 보낸다
csrf() { grep -o 'name="_csrf" value="[^"]*"' | head -1 | sed 's/.*value="//;s/"$//'; }
CSRF=$("${CURL[@]}" "$G/user/login" | csrf)
"${CURL[@]}" -o /dev/null -w "2 Gitea 로그인 %{http_code}\n" \
  --data-urlencode "_csrf=$CSRF" --data-urlencode "user_name=$U" \
  --data-urlencode "password=$(cat "$DIR/.secrets/gitea-$U")" "$G/user/login"

# 3) 처음 로그인하면 권한 승인 화면이 나오므로 승인한다. 이미 승인했으면 바로 콜백 주소로 보낸다
PAGE=$("${CURL[@]}" -w '\n%{http_code} %{redirect_url}' "$AUTH")
LAST=$(echo "$PAGE" | tail -1)
if [[ $LAST == 30* ]]; then
  CB=${LAST#* }
else
  F=$(echo "$PAGE" | sed -n '/<form[^>]*grant/,/<\/form>/p')
  v() { echo "$F" | grep -o "name=\"$1\" value=\"[^\"]*\"" | head -1 | sed 's/.*value="//;s/"$//;s/&amp;/\&/g'; }
  CSRF=$(echo "$PAGE" | csrf)
  CB=$("${CURL[@]}" -o /dev/null -w '%{redirect_url}' \
    --data-urlencode "_csrf=$CSRF" --data-urlencode "client_id=$(v client_id)" \
    --data-urlencode "state=$(v state)" --data-urlencode "scope=$(v scope)" \
    --data-urlencode "nonce=$(v nonce)" --data-urlencode "redirect_uri=$(v redirect_uri)" \
    --data-urlencode "granted=true" "$G/login/oauth/grant")
  echo "3 권한 승인 -> ${CB%%\?*}"
fi

# 4) 콜백 주소에서 ArgoCD 또는 oauth2-proxy가 로그인 쿠키를 발급한다
"${CURL[@]}" -o /dev/null -w "4 콜백 %{http_code} -> %{redirect_url}\n" "$CB"
