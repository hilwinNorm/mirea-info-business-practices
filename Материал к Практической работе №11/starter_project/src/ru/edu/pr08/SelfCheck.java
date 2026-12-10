package ru.edu.pr08;

import java.nio.file.Files;
import java.nio.file.Path;

public class SelfCheck {

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempFile("clients", ".csv");

        Files.writeString(tmp, String.join("\n",
                "inn;name;email",
                "1234567890;Иван;ivan@example.com",
                "123456789;Пётр;petr@example.com",
                "123456789012;Анна;anna@example.com",
                "1234567890;Дубль;dup@example.com",
                "5555555555;" + "x".repeat(46) + ";long@example.com",
                "1234567890;Без почты;bad@@example.com",
                "9999999999;Мария;maria@example.com"
        ));

        ClientRepository repository = new ClientRepository();
        ImportResult result = new ClientImporter(repository).importFile(tmp);

        boolean ok = result.accepted() == 3 && result.errors().size() == 4;

        System.out.println(ok
                ? "PASS"
                : "FAIL accepted=" + result.accepted()
                  + " errors=" + result.errors().size());

        result.errors().forEach(e ->
                System.out.println(e.lineNumber() + ": " + e.message())
        );

        Files.deleteIfExists(tmp);
    }
}