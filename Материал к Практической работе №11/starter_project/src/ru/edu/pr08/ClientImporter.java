package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ClientImporter {

    private final ClientCsvParser parser = new ClientCsvParser();
    private final ClientValidator validator = new ClientValidator();
    private final ClientRepository repository;

    public ClientImporter(ClientRepository r) {
        this.repository = r;
    }

    public ImportResult importFile(Path path) throws IOException {
        ImportResult result = new ImportResult();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String header = reader.readLine(); // первая строка — заголовок

            if (header == null) {
                return result;
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.isBlank()) {
                    result.addError(new ImportError(lineNumber, "пустая строка"));
                    continue;
                }

                try {
                    ClientDraft draft = parser.parse(line, lineNumber);

                    List<String> errors = validator.validate(draft);
                    if (!errors.isEmpty()) {
                        result.addError(new ImportError(
                                lineNumber,
                                String.join("; ", errors)
                        ));
                        continue;
                    }

                    Client client = new Client(
                            draft.inn(),
                            draft.name(),
                            draft.email()
                    );

                    // Политика дубликатов по умолчанию:
                    // повторный ИНН отклоняется, существующая запись не перезаписывается.
                    if (repository.findByInn(client.inn()) != null) {
                        result.addError(new ImportError(
                                lineNumber,
                                "дубликат ИНН: " + client.inn()
                        ));
                        continue;
                    }

                    repository.save(client);
                    result.addAccepted();

                } catch (RuntimeException ex) {
                    result.addError(new ImportError(
                            lineNumber,
                            ex.getMessage() == null
                                    ? "ошибка разбора строки"
                                    : ex.getMessage()
                    ));
                }
            }
        }

        return result;
    }
}