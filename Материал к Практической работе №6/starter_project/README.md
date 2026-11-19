# Практическая работа № 6 — вариант 10

Проект реализует маршрутизацию служебных заявок на Java. В индивидуальном варианте 10 добавлен уровень риска `CRITICAL`, а также метод `addCriticalPay`.

## Сборка и запуск

Из корневой папки проекта:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ru.edu.pr03.SelfCheck
```

Для интерактивного режима:

```bash
java -cp out ru.edu.pr03.SelfCheck --interactive
```

Формат интерактивной заявки: `amount;urgent;risk;personal`, например `10000;true;CRITICAL;false`.
Для выхода введите `exit` или отправьте пустую строку.

## Структура

- `src/ru/edu/pr03/` — исходный код Java.
- `data/sample.csv` — data-driven тесты маршрутизации.
- `diagrams/activity.dot` и `diagrams/activity.png` — Activity-диаграмма.
- `diagrams/class.dot` и `diagrams/class.png` — диаграмма классов.

В `SelfCheck` выполняются 13 базовых unit-проверок, 4 проверки индивидуального варианта и проверки строк из `data/sample.csv`.
