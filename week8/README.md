# Неделя 8 — сборка Fibonacci

Требуется JDK 11+ и Maven 3.9+ либо Gradle 8+. Из каталога проекта:

Maven: `mvn clean package` → `java -jar target/fibonacci-1.0-all.jar 35` → `mvn clean`.

Gradle: `gradle clean build` → `java -jar build/libs/fibonacci-1.0-all.jar 35` → `gradle clean`.

Программа формирует measurements.json (Jackson) и fibonacci.png (JFreeChart); Lombok генерирует конструктор и геттеры Measurement на этапе компиляции, поэтому не требуется в runtime. Все runtime-зависимости включены в fat JAR. Очистка удаляет результаты и стандартные каталоги сборки.

**Статус:** обе сборки, запуск fat JAR, манифест, наличие runtime-зависимостей, создание JSON и PNG и очистка проверены через GitHub Actions (JDK 17, Ubuntu). Журнал: https://github.com/ffastlynx-svg/test/actions/runs/49030062788
