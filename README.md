# 📦 Stok & Sipariş Yönetim Sistemi (Inventory & Order Management API)

Bu proje, Spring Boot tabanlı tam teşekküllü bir **Stok ve Sipariş Yönetimi REST API**'si ve ona bağlanan bir **Android Mobil Uygulaması** içermektedir. Proje, sektörel standartlara (JWT Security, Concurrent Transactions, Optimistic Locking, Dockerization) uygun olarak tasarlanmıştır.

---

## 🚀 Özellikler (Features)

### 🛠 Backend (Spring Boot 3)
* **JWT (JSON Web Token) Kimlik Doğrulama:** Stateless oturum yönetimi.
* **Rol Bazlı Erişim (RBAC):** `ROLE_ADMIN` (Ürün ekleme, stok güncelleme, sipariş onaylama) ve `ROLE_USER` (Sipariş oluşturma) yetkileri.
* **Optimistic Locking:** Eşzamanlı (*Concurrent*) siparişlerde aynı ürünün stoklarına birden fazla kullanıcının aynı anda müdahale edip asenkron hatalara (*Race Condition*) yol açmasını engelleyen sürüm kontrol mantığı (`@Version`).
* **Transactional Bütünlük:** Sipariş oluşturulurken ürün stoklarının düşülmesi ve faturanın kesilmesi işlemlerinin tek bir `@Transactional` yapı altında atomik olarak gerçekleşmesi.
* **State Machine:** Sipariş durumlarının `CREATED -> PAID -> SHIPPED` döngüsünde ilerlemesi ve geçersiz durum güncellemelerinin Engellenmesi. Sipariş iptalinde (`CANCELLED`) stokların otomatik geri iadesi.
* **Global Exception Handling:** Tüm hataların (Stok yetersizliği, yetkisiz erişim vb.) standart bir JSON formatında kullanıcıya dönmesi.
* **Docker & Docker-Compose:** API ve PostgreSQL veritabanının tek tıkla izole konteynerlarda ayağa kaldırılması.
* **Swagger/OpenAPI UI:** Test edilebilir, token entegrasyonlu ve detaylı API dokümantasyonu.

### 📱 Mobil Frontend (Android - Kotlin/Java)
* **Retrofit & OkHttp:** API ile asenkron Restful haberleşme altyapısı.
* **Auth Interceptors:** Token bazlı API isteklerinde Header'a dinamik JWT Token enjeksiyonu.
* **TokenManager:** Başarılı giriş sonrası alınan oturum token'ının cihazda (SharedPreferences kullanarak) güvenli saklanması.
* **RecyclerView & Pagination:** Spring Boot'tan sayfalı (Pageable) olarak dönen büyük veri setlerinin listede akıcı bir şekilde render edilmesi.

---

## 💻 Kullanılan Teknolojiler (Tech Stack)

### Backend
* **Java 17** & **Spring Boot 3.2.3**
* Spring Data JPA / Hibernate
* Spring Security (JWT)
* PostgreSQL 15 & H2 in-memory Database (Geliştirme profili için)
* JUnit 5 & Mockito (Testler)
* Docker & Docker Compose
* Maven Wrapper
* Swagger (springdoc-openapi)

### Frontend (Android)
* Kotlin / Java
* Retrofit2 / Gson
* AndroidX & Material Design 3

---

## 🛠 Kurulum ve Çalıştırma (Installation)

Projeyi kendi bilgisayarınızda çalıştırmak için aşağıdaki adımları izleyebilirsiniz.

### 1️⃣ Geliştirici Modu (PostgreSQL kurmadan hızlıca denemek için)
Sisteminizde veritabanı olmasa bile "dev" ortamındaki tümleşik H2 veritabanıyla projeyi test edebilirsiniz:
```bash
./mvnw spring-boot:run
# veya (Geliştirici ortamınızı tam garantilemek için)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```
* **Swagger UI (Test için):** `http://localhost:8080/swagger-ui.html`
* **H2 Database Console:** `http://localhost:8080/h2-console` (Bütün tabloları `jdbc:h2:mem:inventory_dev` url'i ile izleyebilirsiniz).

### 2️⃣ Üretim Modu (Docker ile Tam Kurulum)
Sisteminizde Docker kurulu ise veritabanı kurulumuyla hiç uğraşmadan tüm projeyi tek tıkla ayaklandırabilirsiniz:
```bash
docker-compose up --build -d
```
Bu komut; `inventory-db` adında PostgreSQL konteynerini ve `inventory-api` adında Maven ile sıfırdan derlenmiş Java konteynerinizi oluşturup birbirine bağlar.

---

## 📡 Temel API Endpoint'leri
Tokenli erişim gereken endpointler (`*`) ile işaretlenmiştir.

### 🔐 Kimlik (Authentication)
* `POST /api/auth/register` - Yeni kullanıcı veya admin kaydı
* `POST /api/auth/login` - Giriş işlemi ve JWT alınması

### 📦 Stok ve Ürünler (Products)
* `GET /api/products` - Tüm ürün listesi (Herkese açık)
* `POST /api/products` - Yeni ürün ekle (*Sadece ADMIN)
* `PUT /api/products/{id}/stock` - Stok miktarını güncelle (*Sadece ADMIN)

### 🛒 Siparişler (Orders)
* `POST /api/orders` - Yeni sipariş oluştur (`productId` ve `quantity` içerir) (*Sadece Auth User)
* `GET /api/orders` - Sipariş geçmişi (*Sadece Auth User)
* `GET /api/orders/{id}` - Sipariş detayları (*Sadece Auth User)
* `PUT /api/orders/{id}/status` - Sipariş sürecini güncelle (CREATED, PAID vb.) (*Sadece ADMIN)

---

## 📈 Testler
Proje hem birim (**Unit Test**) hem de entegrasyon (**Integration Test**) testlerine sahiptir. Özellikle **Optimistic Locking** ve Eşzamanlılık (Concurrency) durumları otomatize edilmiş testlerle sınanmıştır.

Testleri çalıştırmak için:
```bash
./mvnw test
```

## 👨‍💻 Yazar
* **Muhammed Çakırgöz** - *Full Stack Developer*
