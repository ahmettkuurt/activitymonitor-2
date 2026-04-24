# ActivityMonitor

Kurumsal düzeyde çalışan aktivite izleme sistemi. Üç ana bileşenden oluşur: **Agent** (C# .NET 8), **Backend API** (Spring Boot 3.3 / Java 21) ve **Web Paneli** (React 18 + TypeScript).

---

## Mimari Genel Bakış

```
┌─────────────────────────────────────────────────────────────────┐
│                        Web Panel (React 18)                     │
│   Dashboard │ Cihazlar │ Aktivite │ Ekran Görüntüleri           │
│   React Query + Zustand + STOMP WebSocket                       │
└─────────────────────────┬───────────────────────────────────────┘
                          │ HTTPS / JWT
┌─────────────────────────▼───────────────────────────────────────┐
│                   Backend API (Spring Boot 3.3)                 │
│   Hexagonal Architecture (Ports & Adapters)                     │
│   Domain │ Application │ Adapters (Web, Persistence, Storage)   │
│   PostgreSQL │ MinIO/S3 │ WebSocket (STOMP)                     │
└──────────────────┬──────────────────────────────────────────────┘
                   │ mTLS (mutual TLS)
┌──────────────────▼──────────────────────────────────────────────┐
│                    Agent (C# .NET 8)                            │
│   Windows: Win32 API (GetForegroundWindow, RawInput)            │
│   macOS: NSWorkspace + CGEventSource                            │
│   AES-256-GCM şifreleme │ SQLite offline buffer │ Polly retry   │
└─────────────────────────────────────────────────────────────────┘
```

---

## Bileşenler

### Agent (`/agent`)

C# .NET 8 Worker Service. Platform bağımsız mimari ile Windows ve macOS'u destekler.

| Modül | Açıklama |
|---|---|
| `ActivityMonitor.Core` | Domain modelleri ve interface tanımları |
| `ActivityMonitor.Infrastructure` | AES-GCM şifreleme, SQLite buffer, HTTP istemcisi, Polly retry |
| `ActivityMonitor.Windows` | Win32 API ile pencere/girdi takibi |
| `ActivityMonitor.MacOS` | NSWorkspace/CGEventSource ile macOS takibi |
| `ActivityMonitor.Host` | DI konfigürasyonu, Worker Service, platform seçimi |

**Özellikler:**
- 5 saniyede bir aktif pencere ve girdi metrikleri toplama
- AES-256-GCM ile ekran görüntüsü şifreleme (5 dakikada bir)
- Çevrimdışı SQLite buffer (ağ kesintisi toleransı)
- Polly ile üstel geri çekilme (exponential backoff) retry

### Backend API (`/backend`)

Spring Boot 3.3 + Java 21. Hexagonal (Ports & Adapters) mimarisi.

| Modül | Açıklama |
|---|---|
| `activitymonitor-domain` | Domain modelleri, inbound/outbound port interface'leri |
| `activitymonitor-application` | Use case implementasyonları (servisler) |
| `activitymonitor-adapters-web` | REST controller'lar, DTO'lar, JWT güvenliği |
| `activitymonitor-adapters-persistence` | JPA entity'leri, Spring Data repository'leri, Flyway migration |
| `activitymonitor-adapters-storage` | AWS S3 / MinIO ekran görüntüsü depolama |
| `activitymonitor-adapters-messaging` | WebSocket STOMP gerçek zamanlı event yayını |
| `activitymonitor-api` | Spring Boot main class, güvenlik konfigürasyonu |

**Özellikler:**
- Çift kimlik doğrulama: Agent için mTLS, Admin için JWT
- Java 21 Virtual Threads (Project Loom) ile yüksek eşzamanlılık
- Flyway ile veritabanı migration yönetimi
- Spring Boot Actuator + Prometheus metrikleri
- Resilience4j circuit breaker ve retry

### Web Paneli (`/web`)

React 18 + TypeScript + TailwindCSS + Vite.

| Özellik | Teknoloji |
|---|---|
| State yönetimi | Zustand |
| Sunucu state | TanStack Query (React Query) |
| Gerçek zamanlı | STOMP over WebSocket |
| Grafikler | Recharts |
| Tarih işleme | date-fns (Türkçe locale) |
| İkonlar | Lucide React |

**Sayfalar:**
- **Dashboard**: Genel istatistikler, cihaz listesi, uygulama kullanım grafiği, canlı aktivite akışı
- **Cihazlar**: Tüm cihazların durumu ve listesi
- **Cihaz Detayı**: Aktivite özeti, verimlilik skoru, uygulama kullanımı, aktivite tablosu
- **Ekran Görüntüleri**: Şifreli görüntü listesi, WebCrypto AES-GCM deşifre ile indirme

---

## Hızlı Başlangıç

### Gereksinimler

- Docker 24+ ve Docker Compose v2
- (Geliştirme için) Java 21, .NET 8 SDK, Node.js 20+

### Docker ile Çalıştırma

```bash
# 1. Depoyu klonla
git clone <repo-url>
cd activitymonitor

# 2. Ortam değişkenlerini ayarla
cp .env.example .env
# .env dosyasını düzenle (JWT_SECRET, şifreler vb.)

# 3. Tüm servisleri başlat
docker compose up -d

# 4. Logları izle
docker compose logs -f backend
```

**Erişim Noktaları:**

| Servis | URL | Varsayılan Kimlik Bilgileri |
|---|---|---|
| Web Paneli | http://localhost:3000 | admin / admin123 |
| Backend API | http://localhost:8080 | — |
| MinIO Console | http://localhost:9001 | minioadmin / minioadmin |
| RabbitMQ Yönetim | http://localhost:15672 | activitymonitor / activitymonitor |
| Prometheus | http://localhost:9090 | — |
| Grafana | http://localhost:3001 | admin / admin |

---

## Geliştirme Ortamı

### Backend

```bash
cd backend

# PostgreSQL, RabbitMQ, MinIO başlat (sadece altyapı)
docker compose up -d postgres rabbitmq minio minio-init

# Maven ile derle ve çalıştır
./mvnw spring-boot:run -pl activitymonitor-api -am
```

### Web Paneli

```bash
cd web
pnpm install
pnpm run dev
# http://localhost:5173 adresinde çalışır
```

### Agent (Windows)

```bash
cd agent
dotnet restore
dotnet run --project ActivityMonitor.Host
```

---

## Güvenlik Mimarisi

### Agent → Backend (mTLS)
Agent, backend ile mutual TLS kullanarak iletişim kurar. Her agent kurulumunda benzersiz bir istemci sertifikası oluşturulur.

### Admin → Backend (JWT)
Web paneli, JWT Bearer token ile kimlik doğrular. Access token (15 dk) + Refresh token (7 gün) stratejisi.

### Ekran Görüntüsü Şifreleme (AES-256-GCM)
1. Agent, her ekran görüntüsünü AES-256-GCM ile şifreler
2. Şifreli veri MinIO/S3'e yüklenir
3. Admin indirme isteğinde presigned URL + nonce + authTag döner
4. Tarayıcı WebCrypto API ile deşifre eder

---

## API Referansı

### Agent Endpoint'leri (mTLS)

| Method | Path | Açıklama |
|---|---|---|
| `POST` | `/api/v1/agent/activities` | Aktivite batch yükle |
| `POST` | `/api/v1/agent/screenshots` | Şifreli ekran görüntüsü yükle |
| `POST` | `/api/v1/agent/lifecycle` | Lifecycle event gönder |

### Admin Endpoint'leri (JWT)

| Method | Path | Açıklama |
|---|---|---|
| `POST` | `/api/v1/auth/login` | Giriş yap, token al |
| `POST` | `/api/v1/auth/refresh` | Token yenile |
| `POST` | `/api/v1/auth/logout` | Çıkış yap |
| `GET` | `/api/v1/admin/dashboard/stats` | Dashboard istatistikleri |
| `GET` | `/api/v1/admin/dashboard/summaries` | Tüm cihaz özetleri |
| `GET` | `/api/v1/admin/devices` | Cihaz listesi |
| `GET` | `/api/v1/admin/devices/{id}` | Cihaz detayı |
| `GET` | `/api/v1/admin/devices/{id}/summary` | Aktivite özeti |
| `GET` | `/api/v1/admin/devices/{id}/activities` | Aktivite kayıtları (sayfalı) |
| `GET` | `/api/v1/admin/devices/{id}/screenshots` | Ekran görüntüleri (sayfalı) |
| `GET` | `/api/v1/admin/screenshots/{id}/download` | İndirme URL'i + şifre metadata |

---

## Proje Yapısı

```
activitymonitor/
├── agent/                          # C# .NET 8 Agent
│   ├── ActivityMonitor.Core/       # Domain modelleri ve interface'ler
│   ├── ActivityMonitor.Infrastructure/ # Şifreleme, SQLite, HTTP
│   ├── ActivityMonitor.Windows/    # Windows platform implementasyonu
│   ├── ActivityMonitor.MacOS/      # macOS platform implementasyonu
│   └── ActivityMonitor.Host/       # Worker Service ve DI
│
├── backend/                        # Spring Boot 3.3 Backend
│   ├── activitymonitor-domain/     # Domain katmanı
│   ├── activitymonitor-application/ # Use case servisleri
│   ├── activitymonitor-adapters-web/ # REST API adaptörü
│   ├── activitymonitor-adapters-persistence/ # JPA / PostgreSQL
│   ├── activitymonitor-adapters-storage/ # S3 / MinIO
│   ├── activitymonitor-adapters-messaging/ # WebSocket STOMP
│   └── activitymonitor-api/        # Main class ve konfigürasyon
│
├── web/                            # React 18 Web Paneli
│   └── src/
│       ├── components/             # UI bileşenleri
│       ├── pages/                  # Sayfa bileşenleri
│       ├── hooks/                  # React Query hook'ları
│       ├── services/               # API ve WebSocket servisleri
│       ├── store/                  # Zustand store'ları
│       └── types/                  # TypeScript tip tanımları
│
├── monitoring/                     # Prometheus konfigürasyonu
├── docker-compose.yml              # Tüm servisler
└── .env.example                    # Ortam değişkeni şablonu
```

---

## Lisans

Bu proje kurumsal kullanım için geliştirilmiştir.
