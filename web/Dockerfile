# ActivityMonitor Web Panel - Multi-stage Docker build
# Node 22 + Nginx

FROM node:22-alpine AS builder
WORKDIR /app

# Bağımlılıkları kopyala ve yükle
COPY package.json pnpm-lock.yaml* ./
RUN npm install -g pnpm && pnpm install --frozen-lockfile

# Kaynak kodları kopyala ve build et
COPY . .
RUN pnpm build

# Nginx ile serve et
FROM nginx:1.27-alpine
WORKDIR /usr/share/nginx/html

# Nginx konfigürasyonu
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Build çıktısını kopyala
COPY --from=builder /app/dist .

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
