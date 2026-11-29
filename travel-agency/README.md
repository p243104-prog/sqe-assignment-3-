# Voyara — Premium Travel Agency Website & Booking Application

A complete, production-structured travel agency platform built with **Java 21,
Spring Boot 3.4, Spring Security, Spring Data JPA and Thymeleaf**. The frontend
is server-rendered **HTML5 + CSS3** with a small amount of progressive-enhancement
vanilla JavaScript — no JavaScript frameworks, no TypeScript.

## Quick start (local machine)

Prerequisites: JDK 17+ and Maven 3.8+ (or use the Maven wrapper of your choice).

```bash
# 1. Build the executable jar
mvn clean package

# 2. Run it
java -jar target/voyara-travel-agency.jar

# 3. Open the site (default context path is /app)
#    http://localhost:8080/app/
```

First boot creates the database schema, seeds the catalog and creates the
administrator account. Subsequent boots are fully idempotent — content you
added is never overwritten.

## First login / accounts

| Role   | Email               | Password       | Notes                                   |
|--------|---------------------|----------------|-----------------------------------------|
| ADMIN  | admin@voyara.travel | Voyara#Admin2025 | Override via `ADMIN_EMAIL`/`ADMIN_PASSWORD` env vars before first boot |
| USER   | demo@voyara.travel  | Voyara#Demo2025  | Demo customer account                   |

Change these immediately for any real deployment (Profile → Change password,
or set the environment variables).

## Database

- **Default (development/sandbox):** H2 in file mode with MySQL compatibility,
  stored in `./data/voyara.mv.db`. Zero installation, persists across restarts.
  Dev-only console at `/app/h2-console`.
- **Production (MySQL/MariaDB):** activate the bundled profile:

```bash
mysql -e "CREATE DATABASE voyara CHARACTER SET utf8mb4;"
java -jar target/voyara-travel-agency.jar --spring.profiles.active=mysql \
     -DDB_USER=youruser -DDB_PASSWORD=yourpass
```

`src/main/resources/application-mysql.properties` holds the connector settings
(host/port/name overridable via `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`,
`DB_PASSWORD`). All schema is managed by JPA `ddl-auto=update`; the domain model
is normalized (FKs, unique constraints) and portable across H2/MySQL.

## Feature map

**Public site** — homepage (hero, search band, featured destinations/packages,
categories, testimonials, journal, newsletter), destination pages with gallery,
package catalog with keyword/category/destination filters + sorting +
pagination, package detail (itinerary accordion, inclusions, real departure
table with seat counts, live server-computed quote widget, moderated reviews),
blog, FAQs, about, contact form, custom-trip brief form, sitemap.xml + robots.txt.

**Customer accounts** — registration (BCrypt), login/logout (CSRF-protected),
dashboard with next-trip card and notifications, booking list with live status,
saved-trips wishlist, profile & password management, post-trip reviews
(moderated).

**Booking workflow** — 8 statuses:
`PENDING → AWAITING_PAYMENT → PAYMENT_SUBMITTED → CONFIRMED → COMPLETED`, with
`CANCELLED`, `REJECTED` (payment verification failed), `REFUNDED`. Every booking
gets a unique reference (`TA-YYYY-NNNNNN`), a server-computed price snapshot
(the browser never submits prices), and real seat reservation/release on the
chosen departure.

**Payments** — manual bank transfer only: the customer submits the transfer
reference, an admin verifies it against the bank and approves/rejects. Nothing
is ever simulated as "paid".

**Admin panel** (`/app/admin`, role ADMIN) — dashboard (bookings by status,
6-month chart, top destinations, pending-work tiles), bookings management with
payment verification, payments ledger, destination & package CRUD (itinerary
rows, departures with seat keeping, gallery URLs), inquiries (contact +
custom-trip) with status workflow, review moderation, journal CMS (HTML), FAQ
manager, user management (roles, enable/disable), subscribers, site settings
(site name, contact details, bank transfer details, social links).

## Security measures

- BCrypt password hashing (strength 12); passwords never logged or stored plain.
- Spring Security filter chain: role-based access (`ROLE_ADMIN` for /admin/**,
  authentication for account/booking areas), method-level `@PreAuthorize`.
- CSRF protection on all state-changing POSTs (cookie-backed token rendered
  into every Thymeleaf form).
- Server-side validation on every form (Bean Validation) plus business-rule
  checks (seat availability, departure/package consistency, traveler counts,
  price recomputation).
- HTML auto-escaped by Thymeleaf (`th:text`); admin-authored blog HTML is the
  only trusted content.
- Sessions: HTTP-only cookie, 90-minute timeout, invalidation on logout.
- No secrets in code: admin credentials, DB credentials are env-overridable.

## Known limitations (intentional, documented)

- No email/SMTP: notifications are in-app; payment verification replaces the
  email loop a gateway would provide.
- No card gateway by design — the assignment requires a real manual payment
  workflow instead of a fake one.
- Images are hotlinked demo photography (replace with licensed assets).
- `/app/source-download` serves the source zip for convenience — remove it for
  a public deployment.
- File uploads (e.g. image upload to disk/S3) are not implemented; media is
  referenced by URL to keep the build portable.

## Project layout

```
src/main/java/com/voyara/travel/
  TravelAgencyApplication.java
  config/   SecurityConfig, SeedData (idempotent bootstrap)
  entity/   20 JPA entities (User, Role, Destination, TravelPackage, Departure,
            Booking, Traveler, Payment, Inquiry, Testimonial, BlogPost, Faq,
            WebsiteSetting, SavedPackage, Notification, ...)
  repository/ 16 Spring Data repositories
  service/  CatalogService, BookingService (pricing/reference/seats),
            UserService, InquiryService, ContentService, StatsService,
            NotificationService, SettingsService
  web/      Public controllers + GlobalAdvice + admin/ controllers
  dto/      Validated form beans
src/main/resources/
  templates/       Thymeleaf templates (public, booking, account, admin)
  static/          css/style.css, css/admin.css, js/main.js, fonts/, favicon.svg
  application.properties, application-mysql.properties
```
