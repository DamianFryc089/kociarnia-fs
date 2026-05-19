FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .

ARG BUILD_ENV=production
RUN npm run build -- --configuration=${BUILD_ENV}

FROM node:20-alpine AS runtime
WORKDIR /app
COPY --from=build /app/dist/frontend /app/dist/frontend
ENV NODE_ENV=production
ENV PORT=4000
EXPOSE 4000
CMD ["node", "dist/frontend/server/server.mjs"]
