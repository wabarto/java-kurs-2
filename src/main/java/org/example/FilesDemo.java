package org.example;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.opencsv.CSVReader;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FilesDemo {

    static ObjectMapper mapper = new ObjectMapper();
    public static void main(String[] args) throws Exception {
        List<Product> products = new ArrayList<>(List.of(
                new Product("001", "Laptop", new BigDecimal("3999.00"), 0, "ELEKTRONIKA"),
                new Product("002", "Mysz", new BigDecimal("100.00"), 40, "INNE"),
                new Product("003", "Mysz", new BigDecimal("100.00"), 0, "INNE"),
                new Product("004", "Mysz", new BigDecimal("100.00"), 40, "INNE"),
                new Product("005", "Mysz", new BigDecimal("100.00"), 0, "INNE"),
                new Product("006", "Mysz", new BigDecimal("100.00"), 40, "INNE")
        ));

        Path file = Path.of("date", "raporty", "sprzedaz.csv");
        System.out.println(file);

        System.out.println(file.getFileName());
        System.out.println(file.getNameCount());
        System.out.println(file.getParent());
        System.out.println(file.toAbsolutePath());

        Path dir = Path.of("date");
        Path result = dir.resolve("output.json");
        System.out.println(result);

        Path from = Path.of("/home/user");
        Path to = Path.of("/home/user/date/file.txt");

        System.out.println(from.relativize(to));

        Files.createDirectories(Path.of("date"));
        Files.writeString(Path.of("date/produkty.txt"), "Laptop\nMysz\nKlawiatura\n");

        String whole = Files.readString(Path.of("date/produkty.txt"));
        System.out.println(whole.lines().count());

        List<String> lines = Files.readAllLines(Path.of("date/produkty.txt"));
        System.out.println(lines.get(0));


        try (Stream<String> stream = Files.lines(Path.of("date/produkty.txt"))) {
            long count = stream.
                    filter(l -> l.contains("Laptop"))
                    .count();
            System.out.println(count);
        }

        Files.writeString(Path.of("date/produkty.txt"), "test", StandardOpenOption.APPEND);

        List<String> rows = products.stream()
                .map(p -> p.sku() + ", " + p.name() + ", " + p.price())
                .toList();

        Files.write(Path.of("date/produkty.csv"), rows);

        Files.write(Path.of("date/stary.csv"), rows, Charset.forName("windows-1250"));

        String text = Files.readString(Path.of("date/stary.csv"), Charset.forName("windows-1250"));

        // domyslnie UTF-8


        System.out.println(Files.exists(Path.of("date/produkty.txt")));
        System.out.println(Files.isDirectory(Path.of("date")));
        System.out.println(Files.isRegularFile(Path.of("date/produkty.txt")));
        System.out.println(Files.size(Path.of("date/produkty.txt")));
//        Files.createDirectory(Path.of("date/archiwum")); // 1 poziom
//        Files.createDirectories(Path.of("date/1/11/111")); // wiele poziomow


//        Files.copy(Path.of("date/produkty.txt"), Path.of("date/archiwum/produkty.txt"), StandardCopyOption.REPLACE_EXISTING);
//
//        Files.move(Path.of("date/produkty.txt"), Path.of("date/1/produkty.txt"));

//        Files.delete(Path.of("date/archiwum/test.txt"));
        Files.deleteIfExists(Path.of("date/archiwum/test.txt"));


        try (Stream<Path> entries = Files.list(Path.of("date"))) {
            entries.filter(Files::isRegularFile)
                    .map(Path::getFileName)
                    .forEach(System.out::println);
        }

        try (Stream<Path> entries = Files.walk(Path.of("date"), 4)) {
            entries.filter(Files::isRegularFile)
                    .map(Path::getFileName)
                    .forEach(System.out::println);
        }


        try (BufferedReader reader = Files.newBufferedReader(Path.of("date/produkty.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }

        try (Stream<String> stream = Files.lines(Path.of("date/produkty.txt"))) {
            stream.forEach(System.out::println);
        }


        try (BufferedWriter writer = Files.newBufferedWriter(Path.of("date/result.txt"))) {
            writer.write("123");
            writer.newLine();
        }


        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(Path.of("date/tabela.txt")))) {
            pw.printf("%-20s %10s%n", "PRODUKT", "CENA");
            pw.println("-".repeat(31));

        }

        try (InputStream in = Files.newInputStream(Path.of("date/zdjecie.png"));
            OutputStream out = Files.newOutputStream(Path.of("date/snapshot.png"))) {
            byte[] bytes = new byte[8192];
            int read;
            while ((read = in.read(bytes)) != -1) {
                out.write(bytes, 0, read);
            }
        }


        Files.writeString(Path.of("date/produkty.csv"), """
                sku,name,category,price,stock
                1,Laptop,ELEKTRONIKA,3499.0,5
                2,Mysz,INNE,100.00,68
                3,"Popsuty,Wiersz",AKCESORIA
                4,Klawiatura,AKCESORIA,czterysta,5
                """);

        List<Product> loaded = loadProducts(Path.of("date/produkty.csv"));

        System.out.println(loaded);

        exportProducts(products, Path.of("date/eksport.csv"));


        System.out.println(readAllLines(Path.of("date/produkty.csv")));


        readAllLines(Path.of("date/produkty.csv"))
                .forEach(strings -> System.out.println(Arrays.toString(strings)));


        Product laptop = products.get(0);
        String json = mapper.writeValueAsString(laptop);
        System.out.println(json);

        String pretty = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(laptop);
        System.out.println(pretty);

        String list = mapper.writeValueAsString(products);
        System.out.println(list);

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(Path.of("date/produkty.json").toFile(), products);



        String input = """
                {"sku": "001", "name": "Kamera", "category": "ELEKTRONIKA", "price": 899.00, "stock": 7}
                """;
        Product parsedProduct = mapper.readValue(input, Product.class);
        System.out.println(parsedProduct);

        Product fromFile = mapper.readValue(Path.of("date/product.json").toFile(), Product.class);
        System.out.println(fromFile);

        JacksonCustomer c = mapper.readValue("""
                {"name": "Anna", "email": "anna@gmail.com"}
                """, JacksonCustomer.class);



        String listJson = mapper.writeValueAsString(products);
        System.out.println(listJson);

        List<Product> wrong = mapper.readValue(listJson, List.class);
        System.out.println(wrong);

        List<Product> correct = mapper.readValue(listJson, new TypeReference<>() {});
        System.out.println(correct);


        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);


        System.out.println(mapper.writeValueAsString(new FileOrder("1", LocalDate.now(), "123")));


        String response = """
                {
                    "status": "ok",
                    "date": {
                        "product": { "id": 1, "name": "Laptop", "price": 3499.00 },
                        "tags": ["new", "promotion", "closed"]
                    },
                    "meta": { "total": 1, "page": 1 }
                }
                """;

        JsonNode root = mapper.readTree(response);

        System.out.println(root.get("status").asText());
        System.out.println(root.get("meta").get("total").asInt());
//        System.out.println(root.get("date").get("notexists").get("name").asText());

        System.out.println(root.path("date").path("product").path("name").asText());
        System.out.println(root.path("date").path("notexists").path("name").asText());


        JsonNode tags = root.path("date").path("tags");
        if (tags.isArray()) {
            tags.forEach(t -> System.out.println(t.asText()));
        }


        System.out.println(root.has("status"));
        System.out.println(root.path("date").path("product").isObject());

        Product product = mapper.treeToValue(root.path("date").path("product"), Product.class);

        System.out.println(product);

        // budowanie JSON bez klasy

        ObjectNode node = mapper.createObjectNode();
        node.put("status", "ok");
        node.put("count", products.size());

        ArrayNode names = mapper.createArrayNode();
        products.forEach(p -> names.add(p.name()));
        node.set("products", names);

        System.out.println(mapper.writeValueAsString(node));



        Payment payment = new CardPayment(new BigDecimal("199.00"), "1234");
        System.out.println(mapper.writeValueAsString(payment));


        String inputPayment = """
                {
                  "type" : "transfer",
                  "amount" : 199.00,
                  "iban" : "1234"
                }
                """;

        Payment parsedPayment = mapper.readValue(inputPayment, Payment.class);
        System.out.println(parsedPayment);

    }

    static Optional<Product> parseLine(String line, int lineNumber) {
        String[] fields = line.split(",");
        if (fields.length != 5) {
            System.out.printf("Wiersz %d: oczekiwano 5 pól, jest %d%n", lineNumber, fields.length);
            return Optional.empty();
        }

        try {
            return Optional.of(new Product(
                   fields[0].trim(),
                   fields[1].trim(),
                    new BigDecimal(fields[3].trim()),
                    Integer.parseInt(fields[4].trim()),
                    fields[2].trim()
            ));

        } catch (NumberFormatException e) {
            System.out.printf("Wiersz %d: nieprawidlowa liczba, jest %s%n", lineNumber, e.getMessage());
            return Optional.empty();
        }
    }

    static List<Product> loadProducts(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        List<Product> result = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }

            parseLine(line, i + 1).ifPresent(result::add);
        }

        return List.copyOf(result);
    }


    static List<Product> loadLarge(Path file) throws IOException {
        try (Stream<String> lines = Files.lines(file)) {
            return lines.skip(1)
                    .filter(l -> !l.isBlank())
                    .map(l -> parseLine(l, 0))
                    .flatMap(Optional::stream)
                    .toList();
        }
    }

    static void exportProducts(List<Product> list, Path file) throws IOException {
        String csv = Stream.concat(
                Stream.of("sku,name,category,price,stock"),
                list.stream()
                        .map(p -> String.join(",", p.sku(), p.name(), p.category(), p.price().toString(), String.valueOf(p.stock())))
        ).collect(Collectors.joining("\n"));

        Files.writeString(file, csv);
    }

    public static List<String[]> readAllLines(Path filePath) throws Exception {
        try (Reader reader = Files.newBufferedReader(filePath)) {
            try (CSVReader csvReader = new CSVReader(reader)) {
                return csvReader.readAll();
            }
        }
    }
}
