FROM node:20-alpine

ENV NODE_ENV=production
WORKDIR /app

# The service has no runtime dependencies, so drop the package managers
# bundled with the base image. This removes their CVEs from the attack
# surface (flagged by Trivy: cross-spawn, tar).
RUN rm -rf /usr/local/lib/node_modules/npm /usr/local/lib/node_modules/corepack \
      /usr/local/bin/npm /usr/local/bin/npx /usr/local/bin/corepack /opt/yarn* \
      /usr/local/bin/yarn /usr/local/bin/yarnpkg

COPY package.json ./
COPY src ./src

USER node
EXPOSE 3000

HEALTHCHECK --interval=30s --timeout=3s --retries=3 \
  CMD wget -qO- http://127.0.0.1:3000/healthz || exit 1

CMD ["node", "src/server.js"]
