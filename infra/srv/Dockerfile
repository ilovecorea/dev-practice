FROM ubuntu:24.04
RUN apt-get update \
 && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends \
      sysstat stress-ng fio procps util-linux tzdata \
 && rm -rf /var/lib/apt/lists/*
CMD ["sleep", "infinity"]
