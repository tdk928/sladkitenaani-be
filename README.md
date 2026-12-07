# Сладките на Ани — API

Java 21, Spring Boot 4.2, PostgreSQL, Flyway, JWT, OpenAPI 3.

Java 25 е по-новата LTS, но на тази машина е инсталирана 21 и проектът е фиксиран на нея. Spring Boot 4.2 я поддържа.

## Локално

Базата е PostgreSQL. С Docker:

```bash
docker compose up -d
mvn spring-boot:run
```

Без Docker, ако вече имаш PostgreSQL на `localhost:5432`, създай база и потребител `sladkitenaani` / `sladkitenaani`.

- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
Админът идва от `ADMIN_EMAIL` и `ADMIN_PASSWORD`. Локалните стойности са в `application.yml`.

Смени `ADMIN_EMAIL`, `ADMIN_PASSWORD` и `JWT_SECRET` преди реален deploy.

## Мейл

Безплатен за малък обем през SMTP (например Gmail с app password). По подразбиране е изключен и новата поръчка се пише само в лога.

```bash
export MAIL_ENABLED=true
export MAIL_HOST=smtp.gmail.com
export MAIL_PORT=587
export MAIL_USERNAME=you@gmail.com
export MAIL_PASSWORD=app-password
export MAIL_ADMIN_TO=ani@example.com
export MAIL_FROM=you@gmail.com
```

При статус `CONFIRMED` се праща писмо на имейла от поръчката, ако има такъв. SMS и Viber не са включени: не са безплатни.

## Тестове

```bash
mvn test
```

Интеграционният тест вдига PostgreSQL през Testcontainers. Трябва работещ Docker.
