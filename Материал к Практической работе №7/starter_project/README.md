# Практическая работа № 7 — ООП в Java

Консольное приложение для формирования заказа оборудования сотрудника.
Проект использует Java 16+ (`record` для `Employee`) и не требует Maven или внешних библиотек.

## Индивидуальный вариант

**Вариант 10.**

- Часть А: `Order.addProduct` запрещает повторное добавление товара с уже существующим `productId` и выбрасывает `IllegalStateException`. Количество не объединяется.
- Часть Б: `OrderService.addDuplicateCheck(Order order, String productId)` возвращает `true`, если товар с таким ID уже есть в заказе, иначе `false`.

## Структура

```text
starter_project/
├── data/sample.csv
├── diagrams/
│   ├── activity.dot
│   ├── activity.png
│   ├── class.dot
│   └── class.png
├── src/ru/edu/pr04/
│   ├── Product.java
│   ├── Employee.java
│   ├── OrderItem.java
│   ├── Order.java
│   ├── OrderStatus.java
│   ├── OrderService.java
│   └── SelfCheck.java
├── run_selfcheck.bat
├── run_selfcheck.sh
├── .gitignore
└── DECISIONS.md
```

## Сборка и запуск

Из каталога `starter_project`:

**Windows:**

```bat
run_selfcheck.bat
```

**Linux / macOS:**

```bash
./run_selfcheck.sh
```

Скрипт компилирует исходники в `out/`, запускает 18 базовых проверок, 4 проверки варианта 10, дополнительные проверки и data-driven проверки из `data/sample.csv`.

Для запуска интерактивного режима:

```bash
./run_selfcheck.sh interactive
```

или в Windows:

```bat
run_selfcheck.bat interactive
```

В интерактивном режиме вводите одну позицию в формате:

```text
productId;name;price;quantity
```

Пустая строка или `exit` завершает ввод. После каждой попытки программа показывает количество позиций и сумму заказа.

## Ключевые правила

- `Product`: `id` и `name` не могут быть `null` или пустыми; `price` должен быть больше нуля.
- `OrderItem`: `product` обязателен; `quantity` находится в диапазоне `[1, 100]`.
- `Order`: подтверждённый заказ нельзя изменять; пустой заказ нельзя подтвердить.
- В варианте 10 дубликат `productId` отклоняется исключением.
- `total()` пересчитывает сумму при каждом вызове.
- `getItems()` возвращает неизменяемую копию через `List.copyOf`.

## Диаграммы

Исходники Graphviz находятся в `diagrams/*.dot`; PNG-файлы построены из этих DOT-файлов.

Для повторной генерации PNG при установленном Graphviz:

```bash
dot -Tpng -Gdpi=160 diagrams/activity.dot -o diagrams/activity.png
dot -Tpng -Gdpi=160 diagrams/class.dot -o diagrams/class.png
```
