FROM ubuntu:24.04
RUN mkdir /app && echo "version 1" > /app/version.txt
RUN dd if=/dev/zero of=/app/data.bin bs=1M count=20
COPY hello.sh /app/hello.sh
CMD ["sleep", "infinity"]
