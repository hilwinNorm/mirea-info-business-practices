package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;

public class ClientValidator {

    // Вариант 8: дополнительная проверка строки, параметр 45.
    // Длина имени не должна превышать 45 символов.
    public static final int MAX_NAME_LENGTH = 45;

    public List<String> validate(ClientDraft d) {
        List<String> errors = new ArrayList<>();

        if (d == null) {
            errors.add("запись отсутствует");
            return errors;
        }

        String inn = d.inn();
        if (inn == null || !(inn.matches("\\d{10}") || inn.matches("\\d{12}"))) {
            errors.add("ИНН должен содержать 10 или 12 цифр");
        }

        String name = d.name();
        if (name == null || name.isBlank()) {
            errors.add("имя обязательно");
        } else if (name.length() > MAX_NAME_LENGTH) {
            errors.add("длина имени не должна превышать "
                    + MAX_NAME_LENGTH + " символов");
        }

        String email = d.email();
        if (email == null || !isValidEmail(email)) {
            errors.add("email должен содержать один @ и непустые части слева и справа");
        }

        return errors;
    }

    private boolean isValidEmail(String email) {
        int at = email.indexOf('@');
        return at > 0
                && at == email.lastIndexOf('@')
                && at < email.length() - 1;
    }
}