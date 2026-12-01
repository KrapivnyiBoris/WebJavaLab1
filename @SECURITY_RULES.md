# Правила та стандарти Spring Security (на основі лекцій)

Цей файл містить обов'язкові архітектурні вимоги, бонусні умови та заборони для реалізації Лабораторної роботи №4 у проєкті **Cosmo Cats Intergalactic Marketplace**.

## 1. Загальні правила та Red Flags
- **Жодних секретів у репозиторії:** ЗАБОРОНЕНО комітити приватні ключі (`.pem`, приватний JWK), `client-secret` або захардкоджені API-ключі. Усі секрети передаються через змінні оточення з дефолтними значеннями для локального запуску (наприклад, `${APP_API_KEY:local-dev-cosmo-key}`).
- **Архітектура та пакет:** Усі класи безпеки винести в окремий пакет `com.cosmocats.market.security` (або `config.security`).
- **Stateless API & CSRF:** Для REST API вимкнути CSRF (`csrf.disable()`) та встановити `SessionCreationPolicy.STATELESS`.
- **Закритий периметр (`denyAll`):** ЗАБОРОНЕНО використовувати `.anyRequest().permitAll()`. У кінці `authorizeHttpRequests` завжди закривати доступ через `.anyRequest().denyAll()`, явно дозволяючи лише потрібні ендпоінти (наприклад, `/api/v1/**`, `/actuator/health`).
- **Порядок фільтрів:** Більш конкретні шляхи та правила в `requestMatchers` повинні йти перед загальними (`/**`).
- **Обробка помилок (RFC 9457):** Помилки автентифікації (`401 Unauthorized`) та доступу (`403 Forbidden`), зокрема з кастомних фільтрів та `AuthenticationEntryPoint` / `AccessDeniedHandler`, повинні повертати `ProblemDetail` у стандарті проєкту.

## 2. Базові вимоги + Бонус JWKS (OAuth 2.0 Resource Server + JWT)
- Підключити `spring-boot-starter-oauth2-resource-server`.
- Налаштувати `SecurityFilterChain` (з `@Profile("!no-auth")`) для валідації Bearer JWT токенів через `.oauth2ResourceServer(oauth2 -> oauth2.jwt(...))`.
- **JWKS через WireMock (+1 бонусний бал):**
    - Налаштувати `spring.security.oauth2.resourceserver.jwt.jwk-set-uri` на URL WireMock-сервера, який віддає публічний ключ RSA-256 (`RS256`) у форматі JWKS JSON.
    - Підготувати конфігурацію WireMock (`docker-compose.yml` + JSON-стаб `jwks.json` з публічним ключем RS256) для перевірки в середовищі з Docker, а в інтеграційних тестах використовувати in-process `WireMockExtension` (без вимоги локального Docker).
- **Мапінг ролей з JWT:** Реалізувати кастомний `JwtAuthenticationConverter`, який зчитує ролі/права з клеймів JWT (наприклад, `roles` або `authorities`) і конвертує їх у `SimpleGrantedAuthority` з префіксом `ROLE_`.

## 3. Варіант 1: Кастомний фільтр (API Key Filter)
- Створити кастомний фільтр `ApiKeyAuthenticationFilter`, що наслідує `OncePerRequestFilter`.
- Фільтр перевіряє наявність та валідність заголовка `X-API-Key` (значення береться з конфігурації `app.security.api-key`).
- Якщо ключ відсутній або невалідний — фільтр перериває ланцюг (не викликає `filterChain.doFilter`) і через `AuthenticationEntryPoint` повертає `401 Unauthorized` з `ProblemDetail`.
- Вбудувати фільтр у `SecurityFilterChain` через `http.addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class)`.

## 4. Бонус: Method Level Security (+1 бал)
- Увімкнути `@EnableMethodSecurity` у конфігурації безпеки.
- Захистити методи сервісного шару (`ProductServiceImpl`) анотаціями `@PreAuthorize` (наприклад, читання товарів дозволено `hasAnyRole('COSMO_CAT', 'COSMO_ADMIN')`, а створення/оновлення/видалення — лише `hasRole('COSMO_ADMIN')`).

## 5. Бонус: No-Auth Profile (+1 бал)
- Створити профіль `no-auth` (`application-no-auth.yml` + `@Profile("no-auth")` конфігурація) для локального запуску без зовнішнього OAuth2-сервера та API Key.
- Щоб `@PreAuthorize` на сервісах продовжував працювати в профілі `no-auth`, додати mock-фільтр (`OncePerRequestFilter`), який автоматично встановлює в `SecurityContextHolder` автентифікованого мок-користувача з ролями з `application-no-auth.yml`.

## 6. Тестування (Поріг JaCoCo >80%)
- Підключити `spring-security-test`.
- Адаптувати існуючі `@WebMvcTest` тести контролерів (використовуючи `@WithMockUser` або `.with(jwt())` та заголовок `X-API-Key`), щоб усі попередні тести проходили.
- Написати тести безпеки, що підтверджують:
    1. Відсутність токена або невалідний `X-API-Key` повертає `401 Unauthorized`.
    2. Недостатня роль для `@PreAuthorize` повертає `403 Forbidden`.
    3. Валідний підписаний RS256 JWT (перевірений через WireMock JWKS) + валідний `X-API-Key` успішно надають доступ (`200`/`201`).
    4. Профіль `no-auth` дозволяє виконувати запити без заголовків авторизації.