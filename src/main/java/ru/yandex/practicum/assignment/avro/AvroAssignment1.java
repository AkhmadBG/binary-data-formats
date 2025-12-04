package ru.yandex.practicum.assignment.avro;

import lombok.extern.slf4j.Slf4j;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;
import com.example.model.Gender;
import com.example.model.User;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class AvroAssignment1 {
    public static void main(String[] args) throws IOException {
        byte[] bytes = serialize(getUser());
        log.info("\n\nСкопируйте строку ниже в поле ответа на сайте Практикума:\n\n{}",
                HexFormat.of().formatHex(bytes));
    }

    public static byte[] serialize(User user) throws IOException {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        ByteArrayOutputStream outputStream = null;
        BinaryEncoder encoder = null;

        try {
            // Используем SpecificDatumWriter, так как User генерируется из Avro схемы
            DatumWriter<User> datumWriter = new SpecificDatumWriter<>(User.class);
            outputStream = new ByteArrayOutputStream();
            encoder = EncoderFactory.get().binaryEncoder(outputStream, null);

            datumWriter.write(user, encoder);
            encoder.flush();

            return outputStream.toByteArray();
        } finally {
            // Закрываем ресурсы
            if (encoder != null) {
                try {
                    encoder.flush();
                } catch (IOException e) {
                    // Игнорируем ошибки при закрытии
                }
            }

            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException e) {
                    // Игнорируем ошибки при закрытии
                }
            }
        }
    }

    // этот метод менять нельзя!
    public static User getUser() {
        return User.newBuilder()
                .setFirstName("Abcde")
                .setGender(Gender.male)
                .setLastName("Fghij")
                .setId(1)
                .setInterests(List.of("swimming", "coding"))
                .setBirthdate(LocalDate.of(2024, 1, 1))
                .setContacts(new LinkedHashMap<>(Map.of(
                        "Ivan", "+7 (123) 456-78-13",
                        "Maria", "+7 (456) 789-12-34"
                )))
                .build();
    }
}
