# Banking-system-simulator

# Симулятор банковской системы (тема B2)

Консольное Java-приложение: клиенты, текущие / сберегательные / кредитные счета, пополнение, снятие,
переводы, начисление процентов и комиссий в конце месяца, выписки и отчёты. Данные сохраняются в CSV-файлы
и загружаются при следующем запуске.

 Автор(ы): Ихсанов Аймирхан, Даниярұлы Еділ, Ибрагимбеков Ернар

## Возможности

| Пункт меню | Что делает |
|---|---|
| 1. Зарегистрировать клиента | ФИО + телефон `+7XXXXXXXXXX` (с проверкой) |
| 2. Открыть счёт | Текущий (овердрафт, комиссия), сберегательный (ставка), кредитный (ставка, лимит) |
| 3–4. Пополнить / снять | При нехватке денег — `InsufficientFundsException`, программа не падает |
| 5. Перевод | Атомарный: если снятие не удалось, получатель ничего не получает |
| 6. Выписка | Операции по счёту за период + итоги прихода и расхода |
| 7. Список счетов | 4 вида сортировки: Comparable и 3 Comparator |
| 8. Клиенты и поиск | Поиск по части имени / телефона, капитал клиента |
| 9. Отчёты | Остатки по типам, топ-3 счёта, должники, операции по типам, крупнейшая операция |
| 10. Закрыть месяц | Проценты (сберегательный +, кредитный − на долг), комиссия на текущем счёте |
| 11. Сохранить | Плюс автосохранение после каждой операции и при выходе |

При первом запуске создаются демонстрационные клиенты и счета.

## Как запустить

Нужна **JDK 17+**.

```bash
# Linux / macOS
./run.sh

# Windows
run.bat

# Вручную
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out kz.iitu.bank.app.Main          # данные в ./data
java -cp out kz.iitu.bank.app.Main mydata   # другая папка с данными
```

В IntelliJ IDEA: *File → Open* → папка проекта → пометить `src` как *Sources Root* → запустить `Main`.

Файлы данных (`data/`): `customers.csv`, `accounts.csv`, `transactions.csv`, `audit.log`.
Чтобы начать «с нуля», удалите папку `data`.


## Структура (6 пакетов, 32 класса/интерфейса/enum)

```
kz.iitu.bank
├── app         Main, DemoData                       — точка входа, сборка объектов
├── model       Account, InterestBearingAccount, CheckingAccount, SavingsAccount, CreditAccount,
│               Customer, Transaction, AccountType, TransactionType, Identifiable, AccountFactory
├── repository  Repository<T>, InMemoryRepository<T>, CsvMapper<T>, *CsvMapper, FileStorage
├── service     BankService, ReportService, AccountSorting, TransactionListener,
│               AuditLogListener, LargeOperationAlert
├── exception   BankException, InsufficientFundsException, AccountNotFoundException, InvalidAmountException
└── ui          ConsoleMenu, InputReader
```


## Где в коде каждый критерий оценки

| # | Критерий | Где смотреть |
|---|---|---|
| 1 | UML | `docs/uml-class-diagram.png` — все классы, поля/методы с `+ - #`, наследование, реализация, агрегация, композиция, кратности |
| 2 | Инкапсуляция | Все поля `private`; у `Account` нет `setBalance` — баланс меняется только через `deposit/withdraw/adjustBalance`; проверки в конструкторах и сеттерах `Customer`; `Customer.getAccountIds()` возвращает неизменяемый Set; `static final` константы; `Transaction` — неизменяемый класс |
| 3 | Наследование и полиморфизм | 3 уровня: `Account → InterestBearingAccount → SavingsAccount / CreditAccount`; цепочка `super(...)`; `@Override getAvailableFunds()`, `applyMonthEnd()`; `BankService.runMonthEnd()` вызывает `applyMonthEnd()` через ссылку `Account` по `List<Account>` — без `instanceof` |
| 4 | Абстракция | Абстрактные классы `Account`, `InterestBearingAccount`; интерфейсы `Identifiable`, `Repository<T>`, `CsvMapper<T>`, `TransactionListener`; `BankService` зависит от интерфейсов `Repository` и `TransactionListener` |
| 5 | Исключения | 4 собственных исключения (иерархия от `BankException`); `throws` в сигнатурах; `try/catch/finally` в `ConsoleMenu.run()`; `try-with-resources` в `FileStorage` и `Main`; `InputReader` повторяет вопрос при неверном вводе |
| 6 | Коллекции и generics | `List` (транзакции, наблюдатели), `Set` (счета клиента), `Map` (репозиторий, меню, отчёты); обобщённые `Repository<T extends Identifiable>`, `InMemoryRepository<T>`, `CsvMapper<T>`, методы `<T> topN`, `<T> save/load`, `nextId`; сортировка `Comparable` (`Account.compareTo`) и `Comparator` (`AccountSorting`) |
| 7 | Файлы | `FileStorage`: `Path`, `Files`, CSV; нет файла → пустой старт; битые строки пропускаются с предупреждением; запись через временный файл |
| 8 | Stream API | `ReportService` (8 конвейеров: `groupingBy`, `partitioningBy`, `reducing`, `sorted`, `limit`, `max`), `BankService.getStatement`, `nextId`, `Repository.findBy`; лямбды и ссылки на методы |
| 9 | Функциональность | Меню из 11 пунктов, всё работает, автосохранение |
| 10 | Качество, Git, README | Этот файл; см. план коммитов ниже |

**Шаблоны проектирования:** Фабрика (`AccountFactory`), Наблюдатель (`TransactionListener` + 2 подписчика),
Шаблонный метод (`InterestBearingAccount.applyMonthEnd()` + `interestBase()`), Репозиторий (`Repository<T>`).

## Бизнес-правила

* Сумма операции: > 0, ≤ 100 000 000, не больше 2 знаков после запятой.
* Текущий счёт: можно уйти в минус до овердрафта (по умолчанию 20 000). Если в конце месяца баланс < 50 000 —
  списывается комиссия (по умолчанию 500).
* Сберегательный: в минус нельзя, проценты (по умолчанию 12% годовых) = остаток × ставка / 12.
* Кредитный: можно тратить до лимита (по умолчанию 500 000), проценты (24% годовых) начисляются на долг.
* Деньги хранятся в `BigDecimal`, а не `double`, чтобы не было ошибок округления.

## Why it matters

This project is a full example of a banking system.
Its goal is to help people understand how a bank system works.
It shows this through an example.
My team uses this project.
For my team, it is a way to learn about the banking system.
