# syntax=docker/dockerfile:1

# ---------- Étape 1 : build Angular ----------
FROM node:22-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci

COPY . .
RUN npm run build -- --configuration production

# ---------- Étape 2 : nginx ----------
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
# Builder "application" d'Angular : les fichiers sont dans dist/<projet>/browser
COPY --from=build /app/dist/front-end/browser /usr/share/nginx/html
EXPOSE 80
