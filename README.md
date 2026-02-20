# PC Configurator (Spring Boot + Thymeleaf + PostgreSQL)

Веб-приложение для курсовой работы: сборка ПК из комплектующих, проверка совместимости, расчет метрик, сравнение конфигураций, аудит действий и история цен.

## Технологический стек
- Java 17
- Spring Boot 3.3.x
- Spring Web MVC + Thymeleaf
- Spring Data JPA (Hibernate)
- Spring Validation
- Spring Security (USER/ADMIN)
- PostgreSQL
- Flyway
- springdoc-openapi (Swagger UI)
- JUnit 5
- Lombok

## Основной функционал
- Каталог комплектующих с фильтрацией и поиском.
- Корзина: добавление компонентов и создание сборки из корзины.
- Регистрация и авторизация пользователей.
- Личный кабинет пользователя.
- Сборки:
  - создание/редактирование,
  - ограничения категорий:
    - `single-select`: CPU/GPU/MOTHERBOARD/PSU/CASE,
    - `multi-select`: RAM/STORAGE.
- Проверка совместимости (ошибки/предупреждения + рекомендации).
- Расчет метрик и автопересчет после изменения сборки.
- Сравнение сборок (профили `BUDGET`, `PERFORMANCE`, `VALUE`, `EFFICIENCY`).
- История цен компонентов.
- Аудит действий пользователя и администратора.
- Админ-панель компонентов и правил.
- REST API (`/api/**`) + Swagger UI.
- 3D-превью сборки (`/builds/{id}/preview`) с режимами камеры, exploded view и подсветкой проблем.

## UI и UX
- Полная локализация интерфейса на русский язык.
- Отображение цен в рублях (`₽`).
- Современный светлый/темный режим с переключателем в шапке.
- Микро-анимации карточек, skeleton-загрузка изображений, состояние `Загрузка...` для форм.

## Безопасность
- `BCryptPasswordEncoder` для паролей.
- Роли: `USER`, `ADMIN`.
- Доступ:
  - `/admin/**` — только `ADMIN`
  - `/builds/**`, `/compare`, `/profile/**`, `/cart/**` — `USER`/`ADMIN`
  - `/components/**` — публично
  - `/api/**` — публичный read-only доступ

## Быстрый запуск

### 1. Запуск PostgreSQL
```bash
docker compose up -d
```

### 2. Запуск приложения
```bash
mvn spring-boot:run
```

### 3. Основные страницы
- Каталог: http://localhost:8080/components
- Корзина: http://localhost:8080/cart
- Личный кабинет: http://localhost:8080/profile
- Сборки: http://localhost:8080/builds
- 3D-превью (пример): http://localhost:8080/builds/1/preview
- Сравнение: http://localhost:8080/compare
- Swagger UI: http://localhost:8080/swagger-ui/index.html

## Демо-аккаунты
- Админ: `admin@local` / `admin123`
- Пользователь: `user@local` / `user123`

## Миграции Flyway
- `V1__init.sql` — схема БД, ключи, индексы.
- `V2__seed.sql` — тестовые данные (пользователи, компоненты, сборки и т.д.).
- `V3__add_psu_and_local_images.sql` — дополнительные БП и локальные изображения.
- `V4__use_real_component_images.sql` — привязка реальных изображений компонентов.

## Формулы бизнес-логики
- `total_price = sum(component.price * qty)`
- `total_power = CPU.tdp + GPU.tdp + 60`
- `performance_score = round(cpu_benchmark*0.45 + gpu_benchmark*0.45 + ram_gb*0.05 + (has SSD ? 10 : 0))`
- `perf_per_price = performance_score / total_price` (округление до 3 знаков)

## API
- `GET /api/components?category=CPU`
- `GET /api/builds/{id}`
- `GET /api/builds/{id}/visual`
- `GET /api/compare?ids=1,2&profile=VALUE`
