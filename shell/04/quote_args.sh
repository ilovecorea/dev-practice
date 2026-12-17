#!/bin/bash
# "$@", "$*", $@, $* 가 인자를 몇 개로 넘기는지 비교한다
count() {
  echo "  인자 $#개:$(printf ' [%s]' "$@")"
}
echo '"$@"'; count "$@"
echo '"$*"'; count "$*"
echo '$@';   count $@
echo '$*';   count $*
