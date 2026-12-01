# Практическая работа №8

Инкапсуляция, enum и управление состоянием объекта в Java.

## Структура

- `src/ru/edu/pr03/TripStatus.java` — состояния заявки.
- `src/ru/edu/pr03/BusinessTrip.java` — модель командировки и доменные переходы.
- `src/ru/edu/pr03/BusinessTripService.java` — создание и поиск заявок; метод варианта 10Б.
- `src/ru/edu/pr03/SelfCheck.java` — 24 unit-проверки, data-driven и интерактивный режим.
- `data/sample.csv` — тестовые сценарии.
- `diagrams/` — исходники DOT и PNG диаграмм.

## Сборка и запуск (Windows)

Запустите `run_selfcheck.bat` из любой директории.

## Сборка и запуск (Linux/macOS)

```bash
./run_selfcheck.sh
```

## Интерактивный режим

```bash
java -cp out ru.edu.pr03.SelfCheck --interactive
```
Сначала введите `id;start;end`, например `T-100;2099-12-01;2099-12-03`, затем команды `SUBMIT`, `APPROVE`, `REJECT:<причина>`, `CANCEL`, `COMPLETE`, `STATUS` или `exit`.

## Вариант 10

- Часть А: `submit()` запрещает отправку заявки, если дата начала командировки раньше текущей даты.
- Часть Б: `BusinessTripService.addIsFutureTrip(BusinessTrip trip)` возвращает `true`, если дата начала позже текущей даты.

## Примечание о шаблоне

В предоставленном архиве исходный пакет назывался `ru.edu.pr05`, хотя методичка ПР8 указывает `ru.edu.pr03`. Здесь используется пакет `ru.edu.pr03` в соответствии с методичкой.
