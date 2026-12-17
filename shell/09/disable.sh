#!/bin/bash
# 일부러 단어 분리를 쓰는 곳에만 경고를 끈다
LS_OPTS="-l -t"
ls $LS_OPTS data
# shellcheck disable=SC2086 # 옵션 여러 개를 일부러 나눈다
ls $LS_OPTS data
