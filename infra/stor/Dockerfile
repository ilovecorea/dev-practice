FROM ubuntu:24.04
RUN apt-get update \
 && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends \
      mdadm fio sysstat e2fsprogs util-linux procps tzdata tar gzip bc \
 && rm -rf /var/lib/apt/lists/*
CMD ["sleep", "infinity"]
