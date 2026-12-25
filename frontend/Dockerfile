# ============================================
# Stage 1: Build (Angular con Node dentro de Docker,
# para que el evaluador no necesite Node instalado)
# ============================================
FROM node:20-alpine AS build
WORKDIR /build

COPY package*.json ./
RUN npm ci

COPY . .
RUN npm run build

# ============================================
# Stage 2: Runtime (nginx sirviendo el estático)
# ============================================
FROM nginx:1.25-alpine
COPY --from=build /build/dist/frontend /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
