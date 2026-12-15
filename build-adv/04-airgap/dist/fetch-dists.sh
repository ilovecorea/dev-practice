#!/usr/bin/env bash
# 인터넷망에서 Maven과 Gradle 배포판을 공식 배포 서버에서 받고, 공식 체크섬과 비교한다.
# 체크섬이 같을 때만 반입 대상으로 쓴다(글의 "배포판 올리기" 절).
# 사용법: bash dist/fetch-dists.sh [받을 폴더]   (기본값: dist/files)
set -euo pipefail

OUT="${1:-$(cd "$(dirname "$0")" && pwd)/files}"
mkdir -p "$OUT"
cd "$OUT"

# 배포판과 공식 체크섬 파일. Maven은 SHA-512, Gradle은 SHA-256 파일을 제공한다.
curl -sSfLO https://archive.apache.org/dist/maven/maven-3/3.10.2/binaries/apache-maven-3.10.2-bin.zip
curl -sSfL https://archive.apache.org/dist/maven/maven-3/3.10.2/binaries/apache-maven-3.10.2-bin.zip.sha512 -o m.sha512
curl -sSfLO https://services.gradle.org/distributions/gradle-9.9.3-bin.zip
curl -sSfL https://services.gradle.org/distributions/gradle-9.9.3-bin.zip.sha256 -o g.sha256

# 받은 파일의 체크섬을 계산해 공식 체크섬 파일의 값과 비교한다. 다르면 멈춘다.
m_actual=$(shasum -a 512 apache-maven-3.10.2-bin.zip | cut -d' ' -f1)
g_actual=$(shasum -a 256 gradle-9.9.3-bin.zip | cut -d' ' -f1)
[ "$m_actual" = "$(cut -d' ' -f1 < m.sha512)" ] || { echo "Maven 배포판 SHA-512 불일치"; exit 1; }
[ "$g_actual" = "$(cut -d' ' -f1 < g.sha256)" ] || { echo "Gradle 배포판 SHA-256 불일치"; exit 1; }
echo "Maven  SHA-512 일치: $m_actual"
echo "Gradle SHA-256 일치: $g_actual"

# Wrapper 설정(distributionSha256Sum)에는 두 파일 모두 SHA-256 값을 적는다.
echo "Wrapper에 적을 SHA-256"
shasum -a 256 apache-maven-3.10.2-bin.zip gradle-9.9.3-bin.zip
