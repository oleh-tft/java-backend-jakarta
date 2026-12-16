# Бекенд інтернет-магазину на Java

## Налаштування та запуск

1. Створити БД `java_231` (або налаштувати у `src/main/resources/db.json`).
2. Налаштувати:
   - Папка для завантажених зображень налаштовується у `DiskStorageService.java` (`storagePath`).
   - Тимчасова папка для завантаження форм — у `MixedFormParseService.java` (`tempDirectoryPath`, за замовчуванням `C:/tmp/`).

## Основні ендпоінти

### Авторизація
- **Basic Auth** (`Authorization: Basic <base64(login:password)>`) — для входу (`GET /user`).
- **Bearer Auth** (`Authorization: Bearer <token>`) або query-параметр `?ua=<token>` — для захищених запитів (обробляється в `AuthFilter`).

### REST API
- **Користувачі (`/user`)**
  - `GET /user` — автентифікація (повертає дані користувача та `token`)
  - `POST /user` — реєстрація нового користувача (JSON: `name`, `email`, `login`, `password`)
  - `GET /user/all?page=1&pageSize=10` — список користувачів з пагінацією
  - `GET /user/access?page=1&pageSize=10` — список облікових записів доступу з пагінацією
- **Каталог (`/section`, `/product`)**
  - `GET /section` — дерево розділів товарів з пагінацією
  - `GET /section/{slug}` — розділ із товарами та підрозділами
  - `GET /product/{slug}` — товар з усіма версіями
- **Кошик (`/cart`, потрібна Bearer-авторизація)**
  - `GET /cart` — поточний активний кошик
  - `POST /cart?pvid={id}` — додати версію товару в кошик
  - `PATCH /cart?ciid={id}&inc={delta}` — змінити кількість позиції
  - `DELETE /cart?ciid={id}` — видалити позицію з кошика
  - `DELETE /cart?status=0` — скасувати активний кошик
  - `DELETE /cart?status=1` — оформити замовлення (checkout)
  - `GET /cart/history` — уся історія кошиків користувача
  - `GET /cart/ordered` — тільки оформлені замовлення
  - `GET /cart/dropped` — тільки скасовані кошики
  - `GET /cart/id/{id}` — деталі конкретного кошика
  - `GET /cart/repeat/{id}` — повторити/відновити кошик в активний
- **Файли (`/storage`)**
  - `GET /storage/{filename}` — віддача збережених зображень (`.jpg`, `.png`, `.webp`)

### Вебсторінки (JSP)
- `/` — головна сторінка
- `/db` — перевірка БД та створення таблиць
- `/admin`, `/admin/product`, `/admin/section` — адмін-панель (додавання розділів, товарів та їх версій)
