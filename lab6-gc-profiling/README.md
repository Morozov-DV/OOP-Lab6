# Лабораторна робота №6 — варіант 4

## Дослідження garbage collector

Застосунок інтенсивно створює та звільняє об’єкти `Book`, щоб дослідити:

- зміну використання heap;
- частоту запуску GC;
- тривалість GC-пауз;
- вплив різного розміру heap;
- поведінку G1 Garbage Collector.

## Технології

- Java 17
- Spring Boot 3.3.5
- Spring Data JPA
- H2
- Spring Boot Actuator
- Java GC Logging
- Java Flight Recorder
- JUnit 5 і MockMvc

## Запуск у Codespaces

```bash
cd lab6-gc-profiling
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
mvn clean test
mvn spring-boot:run
```

Після запуску відкрийте порт `8080`.

На кореневій сторінці `/` є простий інтерфейс для запуску GC-навантаження.

## Ручний запуск навантаження

```bash
curl -X POST http://localhost:8080/profiling/gc/run \
  -H "Content-Type: application/json" \
  -d '{
    "cycles": 5,
    "objectsPerCycle": 5000,
    "payloadSizeKb": 4,
    "persistToDatabase": false,
    "requestGcAfterCycle": true
  }'
```

## Порівняння heap

Надати права на виконання:

```bash
chmod +x scripts/*.sh
```

Запустити три профілі:

```bash
./scripts/run-gc-comparison.sh
```

Сценарій послідовно запускає застосунок із:

```text
-Xmx128m
-Xmx256m
-Xmx512m
```

Результати зберігаються у:

```text
logs/gc-128m.log
logs/gc-256m.log
logs/gc-512m.log

logs/result-128m.json
logs/result-256m.json
logs/result-512m.json

recordings/gc-128m.jfr
recordings/gc-256m.jfr
recordings/gc-512m.jfr
```

Короткий аналіз логів:

```bash
./scripts/gc-summary.sh
```

## Очікувана тенденція

- при меншому heap GC запускається частіше;
- при більшому heap GC зазвичай запускається рідше;
- більший heap не завжди означає менші максимальні паузи;
- результати залежать від JVM, навантаження і середовища;
- висновок треба робити за фактичними GC-логами.

## Скриншоти для звіту

1. `mvn clean test` і `BUILD SUCCESS`.
2. Головна сторінка застосунку.
3. Результат GC-навантаження у браузері.
4. Файли `gc-128m.log`, `gc-256m.log`, `gc-512m.log`.
5. Результат `./scripts/gc-summary.sh`.
6. Метрика `/actuator/metrics/jvm.memory.used`.
7. За можливості — відкритий JFR-файл у Java Mission Control.
