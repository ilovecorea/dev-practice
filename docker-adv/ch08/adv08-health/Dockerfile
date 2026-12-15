FROM nginx:1.30
HEALTHCHECK --interval=5s --timeout=2s --start-period=10s --retries=3 \
  CMD curl -fsS -o /dev/null http://localhost/ || exit 1
