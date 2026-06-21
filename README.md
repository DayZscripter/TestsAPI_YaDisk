# Автотесты для Yandex.Disk
## Стек: 
JDK17, JUnit5, Maven, RestAssured
## Как запустить:
1. Склонируйте репозиторий на свой компьютер.
2. Откройте проект в IDE Idea.
3. Получите свой OAuth-токен по адресу: yandex.ru/dev/disk/poligon
4. Укажите OAuth-токен в файле `src/test/resources/config.properties` (пример: token=ваш_OAuth_токен)
5. Запустите команду:
```bash 
  mvn clean test
```
Или кликните правой кнопкой по классу `YandexDiskTests` и выбери `Run`
## Структура автотестов

| HTTP метод | Тест              | Описание теста                              |
|------------|-------------------|---------------------------------------------|
| `PUT` | `testCreateFolder` | Создание новой папки на диске               |
| `GET` | `testGetDiskInfo` | Получение информации о диске (объём, файлы) |
| `POST` | `testUploadFile`  | Загрузка текстового файла                   |
| `DELETE` | `testDeleteFolder` | Удаление папки с проверкой отсутствия       |