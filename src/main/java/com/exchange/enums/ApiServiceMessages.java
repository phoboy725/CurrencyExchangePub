package com.exchange.enums;

public enum ApiServiceMessages {

    CURRENCY_CODE_MISSING("Код валюты отсутствует в адресе"),
    CURRENCY_CODE_DUPLICATE("При обмене коды валют должны отличаться"),
    CODE_NOT_FOUND("Одна или обе валюты из валютной пары не существует в БД"),
    CODE_FIELD_EMPTY("Поле Code не может быть пустым"),
    CODE_ERROR("Код валюты должен состоять из трех заглавных латинских букв"),
    CURRENCY_CODE_ALREADY_EXIST("Валюта с таким кодом уже существует"),
    NAME_FIELD_EMPTY("Поле Name не может быть пустым"),
    NAME_ERROR("Имя валюты должно состоять из (максимум 30ти) латинских букв"),
    CURRENCY_NAME_ALREADY_EXIST("Валюта с таким именем уже существует"),
    SIGN_FIELD_EMPTY("Поле Sign не может быть пустым"),
    SIGN_ERROR("Знак валюты должен состоять из максимум 2х символов: валюта + строчные или заглавные латинские буквы"),
    CURRENCY_NOT_FOUND("Валюта не найдена"),
    FORM_FIELD_ERROR("Ошибка в поле формы/Поле не заполнено"),
    RATE_FIELD_EMPTY("Поле Exchange Rate не может быть пустым"),
    RATE_NUMBER_FORMAT_ERROR("Обменный курс может содержать только цифры"),
    RATE_RANGE_ERROR("Обменный курс не может быть отрицательным, нулевым или > 1000000"),
    RATE_CODES_MISSING("Коды валют пары отсутствуют в адресе"),
    RATE_NOT_FOUND("Обменный курс для пары не найден"),
    RATE_NOT_CORRECT("Неверный формат валютной пары"),
    RATE_ALREADY_EXIST("Валютная пара с таким кодом уже существует"),
    AMOUNT_FIELD_EMPTY("Поле Amount не может быть пустым"),
    AMOUNT_NUMBER_FORMAT_ERROR("Поле Amount может содержать только цифры"),
    AMOUNT_RANGE_ERROR("Amount не может быть отрицательным, нулевым или > триллиона"),
    SUCCESS("Успех"),
    DB_NOT_RESPOND("База данных недоступна");


    private final String message;


    ApiServiceMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
