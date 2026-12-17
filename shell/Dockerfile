# 셸 스크립트 실습 컨테이너: Rocky Linux 9, bash 5.1, ksh93, dash, ShellCheck
FROM rockylinux/rockylinux:9
RUN dnf install -y epel-release \
 && dnf install -y ksh dash ShellCheck procps-ng diffutils findutils file which less vim-minimal glibc-langpack-ko \
 && dnf clean all \
 && useradd -m ops
ENV LANG=C.UTF-8 TZ=Asia/Seoul
USER ops
WORKDIR /home/ops
CMD ["sleep", "infinity"]
