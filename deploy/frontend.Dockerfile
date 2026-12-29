FROM node:22-alpine AS build

WORKDIR /build

COPY frontend/package*.json ./
RUN npm install --no-fund --no-audit

COPY frontend/ ./
RUN npm run build

FROM nginx:1.27-alpine

ENV TZ=Asia/Shanghai

COPY deploy/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/dist /usr/share/nginx/html

EXPOSE 80
