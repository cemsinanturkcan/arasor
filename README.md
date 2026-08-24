# Arasor Backend

**Arasor**, "Arıyorum Panosu" mantığıyla çalışan bir **tersine pazar yeri (reverse marketplace)** backend servisidir. Klasik pazar yerlerinin aksine alıcı, ne istediğini bir talep (demand) olarak ilan eder; satıcılar bu taleplere teklif (offer) verir. Alıcı dilediği teklifi kabul ederek süreci tamamlar.

## Teknoloji Yığını

| Katman | Teknoloji |
|---|---|
| Dil | Java 21 |
| Framework | Spring Boot 3.5 (Web, Validation) |
| ORM / Veri Erişimi | Spring Data JPA + Hibernate |
| Veritabanı | PostgreSQL 16 |
| Önbellek | Redis 7 (Lettuce client) |
| Derleme Aracı | Maven Wrapper (mvnw) |
| Yardımcılar | Lombok, Bean Validation |

## Mimari Yapı

Proje katmanlı (layered) mimariyle organize edilmiştir:

```
src/main/java/com/arasor/
├── ArasorApplication.java      # Giriş noktası
├── controller/                 # REST endpoint'ler (DemandController, OfferController)
├── service/                    # İş kuralları (DemandService, OfferService)
├── repository/                 # Spring Data JPA repository arayüzleri
├── entity/                     # JPA varlıkları: User, Demand, Offer, CategorySubscription
├── dto/                        # İstek/yanıt nesneleri (*CreateRequest, *Response)
├── enums/                      # DemandType, DemandStatus, OfferStatus
├── exception/                  # GlobalExceptionHandler + özel hata tipleri
└── config/                     # CORS vb. yapılandırma (WebConfig)
```

### Alan Modeli

- **User** – Alıcı/satıcı kullanıcı.
- **Demand** – Alıcının ürün/hizmet arayışı; başlık, serbest metin (`rawText`), tip (`PRODUCT`/`SERVICE`), kategori, şehir, bütçe aralığı ve durum (`OPEN`/`CLOSED`) alanlarını taşır.
- **Offer** – Satıcının bir talebe verdiği fiyat/açıklama teklifi.
- **CategorySubscription** – Kullanıcının kategori (+opsiyonel şehir) bazlı abonelikleri; yeni talep bildirimlerinin altyapısı.

Talep listeleme sayfalama (Pageable) ve `category`, `city`, `type`, `status` filtrelerini destekler. Tüm hatalar `GlobalExceptionHandler` üzerinden tutarlı bir `ErrorResponse` formatına dönüştürülür.

## Kurulum

### Gereksinimler

- JDK 21
- Docker & Docker Compose (docker kurulumu için)
- (Lokal geliştirme) Çalışan PostgreSQL ve Redis — hızlıca `docker compose up postgres redis` ile ayağa kaldırılabilir

### Lokal Çalıştırma

```bash
# 1. Bağımlılık servislerini başlat (sadece postgres + redis)
docker compose up -d postgres redis

# 2. Uygulamayı derle ve çalıştır
./mvnw spring-boot:run            # Linux/macOS
.\mvnw.cmd spring-boot:run        # Windows PowerShell: .\mvnw.cmd spring-boot:run
```

Uygulama varsayılan olarak `http://localhost:8080` üzerinde çalışır. Varsayılan bağlantı ayarları (`arasor/arasor@localhost:5432`, redis `localhost:6379`) ortam değişkenleriyle ezilebilir (aşağıdaki tabloya bakın).

### Docker ile Çalıştırma (Tek Komut)

```bash
docker compose up --build
```

Bu komut **backend + postgres + redis** üçlüsünü birlikte ayağa kaldırır:

- `Dockerfile`, çok aşamalı derleme kullanır: ilk aşamada Maven Wrapper + JDK 21 ile jar üretilir, ikinci aşamada yalnızca JRE içeren `eclipse-temurin:21-jre-jammy` imajında çalıştırılır.
- Backend, postgres ve redis sağlık kontrolü geçene kadar bekler (`depends_on: condition: service_healthy`).
- API: `http://localhost:8080/api`

Sistemi durdurmak için:

```bash
docker compose down          # konteynerleri durdurur, veriler volume'da kalır
docker compose down -v       # verileri de siler
```

### Ortam Değişkenleri

| Değişken | Varsayılan | Açıklama |
|---|---|---|
| `POSTGRES_HOST` | `localhost` | PostgreSQL sunucu adresi |
| `POSTGRES_PORT` | `5432` | PostgreSQL portu |
| `POSTGRES_DB` | `arasor` | Veritabanı adı |
| `POSTGRES_USER` | `arasor` | Veritabanı kullanıcısı |
| `POSTGRES_PASSWORD` | `arasor` | Veritabanı şifresi |
| `REDIS_HOST` | `localhost` | Redis sunucu adresi |
| `REDIS_PORT` | `6379` | Redis portu |
| `REDIS_PASSWORD` | *(boş)* | Redis şifresi |

Şema yönetimi şu aşamada Hibernate `ddl-auto: update` ile yapılır.

## REST API

Temel adres: `http://localhost:8080/api`

### Talepler (Demands)

| Metot | Endpoint | Açıklama |
|---|---|---|
| `POST` | `/api/demands` | Yeni talep oluşturur → `201 Created` |
| `GET` | `/api/demands` | Talepleri sayfalı/filtreli listeler (`category`, `city`, `type`, `status`, `page`, `size`, `sort`) |
| `GET` | `/api/demands/{id}` | ID ile tekil talep getirir |
| `PATCH` | `/api/demands/{id}/close?userId=` | Talebi kapatır (yalnızca sahibi kapatabilir) |

### Teklifler (Offers)

| Metot | Endpoint | Açıklama |
|---|---|---|
| `POST` | `/api/offers` | Talebe yeni teklif oluşturur → `201 Created` |
| `GET` | `/api/offers/demand/{demandId}` | Bir talebe gelen tüm teklifleri listeler |
| `PUT` | `/api/offers/{id}/accept?userId=` | Teklifi kabul eder (yalnızca talep sahibi) |

### Örnek İstekler

```bash
# Talep oluştur
curl -X POST http://localhost:8080/api/demands \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"rawText":"2. el bisiklet arıyorum","title":"Bisiklet","type":"PRODUCT","category":"spor","city":"Ankara","budgetMin":1000,"budgetMax":3000}'

# Talep listesi (filtreli)
curl "http://localhost:8080/api/demands?category=spor&city=Ankara&type=PRODUCT&status=OPEN&page=0&size=10"

# Teklif ver
curl -X POST http://localhost:8080/api/offers \
  -H "Content-Type: application/json" \
  -d '{"demandId":1,"sellerId":2,"price":2500,"description":"Temiz bisiklet","imageUrl":"https://example.com/bike.jpg"}'

# Teklifi kabul et
curl -X PUT "http://localhost:8080/api/offers/1/accept?userId=1"
```

## Yol Haritası

- [ ] Kullanıcı kayıt/giriş uçları ve kimlik doğrulama
- [ ] Kategori/şehir aboneliğine göre talep bildirimleri (`ApplicationEventPublisher` + Redis altyapısı için hook mevcut)
- [ ] Test kapsamının genişletilmesi
