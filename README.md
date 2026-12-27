# Менеджер личных финансов

Backend-приложение для управления личными финансами через CLI:
доходы и расходы по категориям, бюджеты, статистика, переводы
между пользователями, сохранение в файлы и экспорт/импорт в CSV.

Упаковывается в Docker-образ и публикуется в GitHub Container Registry (GHCR).

# Запуск приложения из образа

docker pull ghcr.io/zedkod/my-conv-develop-project-2:latest

## Запустить в интерактивном режиме
docker run -it --rm ghcr.io/zedkod/my-conv-develop-project-2:latest
