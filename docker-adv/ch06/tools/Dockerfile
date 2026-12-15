FROM ubuntu:24.04
RUN apt-get update \
 && apt-get install -y --no-install-recommends libcap2-bin iputils-ping \
 && rm -rf /var/lib/apt/lists/*
RUN cp /usr/bin/id /usr/local/bin/suid-id \
 && chmod u+s /usr/local/bin/suid-id
