# ---- Étape 1 : construire le front avec Node ----
FROM node:24-alpine AS build
WORKDIR /front
# Les dépendances d'abord : cette couche reste en cache tant que package-lock.json ne change pas
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

# ---- Étape 2 : servir les fichiers avec nginx, sans Node ----
FROM nginx:stable-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /front/dist /usr/share/nginx/html
EXPOSE 80
