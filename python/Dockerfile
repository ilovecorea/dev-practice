# 파이썬 실습 컨테이너: Rocky Linux 9, Python 3.9(기본 설치), 표준 라이브러리만 쓴다
FROM rockylinux/rockylinux:9
RUN dnf install -y procps-ng diffutils findutils file which less vim-minimal glibc-langpack-ko gzip \
 && dnf clean all \
 && useradd -m ops
ENV LANG=C.UTF-8 TZ=Asia/Seoul
USER ops
WORKDIR /home/ops
CMD ["sleep", "infinity"]
