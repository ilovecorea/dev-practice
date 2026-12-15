#!/bin/bash
# 감리 시정 조치 계획서를 검사한다. 사용: scripts/check-audit.sh [문서 경로]
# 조치도 이견 협의도 없는 지적, 지적 목록에 없는 지적 ID, 담당이나 완료 예정이 빈 조치, 정해진 값이 아닌 상태,
# 결과나 확인 근거가 없는 완료 조치, 협의 결과가 빈 이견이 있으면 종료 코드 1을 돌려준다.
cd "$(dirname "$0")/.." || exit 2
doc=${1:-docs/02-design/audit-design-action.md}
sec() { awk -v s="^## $1\\\\." '$0 ~ s { f = 1; next } /^## / { f = 0 } f && /^\| [A-Z]-[0-9]+ /' "$doc"; }
trim() { echo $1; }
findings=$(sec 2 | awk -F'|' '{ gsub(/ /, "", $2); print $2 }')
actions=$(sec 3); results=$(sec 4); disputes=$(sec 5)
bad=0; planned=0; done_n=0
while IFS='|' read -r _ cid fid _ _ owner due state _; do
  [ -n "$cid" ] || continue
  cid=$(trim $cid); fid=$(trim $fid); state=$(trim $state)
  echo "$findings" | grep -qx "$fid" || { echo "$cid  실패: 지적 목록에 없는 지적 ID $fid"; bad=$((bad + 1)); }
  [ -n "$(trim $owner)" ] && [ -n "$(trim $due)" ] || { echo "$cid  실패: 담당 또는 완료 예정 없음"; bad=$((bad + 1)); }
  case "$state" in
    계획) planned=$((planned + 1)) ;;
    완료)
      done_n=$((done_n + 1))
      row=$(echo "$results" | grep -E "^\| $cid ")
      if [ -z "$row" ]; then
        echo "$cid  실패: 완료했지만 4절에 조치 결과 없음"; bad=$((bad + 1))
      else
        paths=$(echo "$row" | awk -F'|' '{ print $4 }' | grep -oE '`[^`]+`' | tr -d '`')
        [ -n "$paths" ] || { echo "$cid  실패: 확인 근거 없음"; bad=$((bad + 1)); }
        for p in $paths; do [ -e "$p" ] || { echo "$cid  실패: 확인 근거 파일 없음 $p"; bad=$((bad + 1)); }; done
      fi ;;
    *) echo "$cid  실패: 상태 값 \"$state\""; bad=$((bad + 1)) ;;
  esac
done <<< "$actions"
for fid in $findings; do
  echo "$actions" | awk -F'|' -v f="$fid" '{ gsub(/ /, "", $3) } $3 == f { n++ } END { exit n ? 0 : 1 }' && continue
  row=$(echo "$disputes" | grep -E "^\| $fid ")
  if [ -z "$row" ]; then
    echo "$fid  실패: 조치도 이견 협의도 없음"; bad=$((bad + 1))
  elif [ -z "$(trim "$(echo "$row" | awk -F'|' '{ print $4 }')")" ]; then
    echo "$fid  실패: 협의 결과 없음"; bad=$((bad + 1))
  fi
done
echo "지적 $(echo "$findings" | grep -c .)건, 조치 완료 ${done_n}건, 조치 계획 ${planned}건, 이견 $(echo "$disputes" | grep -c .)건, 실패 ${bad}건"
[ "$bad" -eq 0 ]
