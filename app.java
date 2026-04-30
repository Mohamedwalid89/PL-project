import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class app {

    private static final String FILE_NAME = "hotel_management.csv";
    private static final String ADMIN_PASSWORD = "123";
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Hotel Recruitment System ===");
            System.out.println("1. Job Application");
            System.out.println("2. Admin Dashboard");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String option = scanner.nextLine().trim();
            switch (option) {
                case "1":
                    jobApplication();
                    break;
                case "2":
                    adminDashboard();
                    break;
                case "3":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void jobApplication() {
        System.out.println("\n--- Job Application ---");
        System.out.print("Employee ID (leave blank to auto-generate): ");
        String employeeId = scanner.nextLine().trim();

        System.out.print("Full Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Phone Number: ");
        String phone = scanner.nextLine().trim();

        System.out.print("Email Address: ");
        String email = scanner.nextLine().trim();

        System.out.println("Desired Position:");
        List<String> positions = List.of("Receptionist", "Housekeeping", "Manager", "Kitchen Staff", "IT Support");
        for (int i = 0; i < positions.size(); i++) {
            System.out.println((i + 1) + ". " + positions.get(i));
        }
        System.out.print("Select position number: ");
        int posIndex;
        try {
            posIndex = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            posIndex = 1;
        }
        String position = positions.get(Math.max(0, Math.min(posIndex - 1, positions.size() - 1)));

        System.out.print("Years of Experience: ");
        int experience;
        try {
            experience = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            experience = 0;
        }

        System.out.print("Additional Professional Summary: ");
        String notes = scanner.nextLine().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            System.out.println("Please fill in the required fields (Name & Phone).");
            return;
        }

        String applicantId = employeeId.isEmpty()
                ? UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                : employeeId.toUpperCase();

        Map<String, String> data = new LinkedHashMap<>();
        data.put("Employee ID", applicantId);
        data.put("Name", name);
        data.put("Phone", phone);
        data.put("Email", email);
        data.put("Position", position);
        data.put("Experience", String.valueOf(experience));
        data.put("Notes", notes);

        try {
            saveData(data);
            System.out.println("Successfully Submitted! Your Application ID is: " + applicantId);
        } catch (IOException e) {
            System.out.println("Error saving application: " + e.getMessage());
        }
    }

    private static void saveData(Map<String, String> data) throws IOException {
        boolean fileExists = new File(FILE_NAME).exists();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            if (!fileExists) {
                writer.write(String.join(",", data.keySet()));
                writer.newLine();
            }
            writer.write(data.values().stream()
                    .map(app::escapeCsv)
                    .collect(Collectors.joining(",")));
            writer.newLine();
        }
    }

    private static void adminDashboard() {
        System.out.print("\nEnter Admin Password: ");
        String password = scanner.nextLine().trim();
        if (!ADMIN_PASSWORD.equals(password)) {
            System.out.println("Invalid password. Access denied.");
            return;
        }

        List<Map<String, String>> records;
        try {
            records = loadRecords();
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
            return;
        }

        if (records.isEmpty()) {
            System.out.println("No applications received yet.");
            return;
        }

        System.out.println("\n--- Admin Dashboard ---");
        System.out.println("Total Applicants: " + records.size());
        System.out.println("Most Wanted Job: " + mostWantedJob(records));
        System.out.printf("Avg. Experience: %.1f Years%n", averageExperience(records));

        while (true) {
            System.out.println("\nAdmin actions:");
            System.out.println("1. Search records");
            System.out.println("2. Show all records");
            System.out.println("3. Logout");
            System.out.print("Choose an option: ");
            String option = scanner.nextLine().trim();

            if ("1".equals(option)) {
                System.out.print("Search by ID, Name, or Position: ");
                String query = scanner.nextLine().trim().toLowerCase();
                var results = records.stream()
                        .filter(row -> row.values().stream()
                                .anyMatch(value -> value.toLowerCase().contains(query)))
                        .collect(Collectors.toList());
                printRecords(results);
            } else if ("2".equals(option)) {
                printRecords(records);
            } else if ("3".equals(option)) {
                System.out.println("Logged out.");
                return;
            } else {
                System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static List<Map<String, String>> loadRecords() throws IOException {
        if (!Files.exists(Paths.get(FILE_NAME))) {
            return Collections.emptyList();
        }

        List<String> lines = Files.readAllLines(Paths.get(FILE_NAME));
        if (lines.isEmpty()) {
            return Collections.emptyList();
        }

        String[] headers = parseCsvLine(lines.get(0));
        List<Map<String, String>> records = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String[] columns = parseCsvLine(lines.get(i));
            Map<String, String> record = new LinkedHashMap<>();
            for (int j = 0; j < headers.length; j++) {
                record.put(headers[j], j < columns.length ? columns[j] : "");
            }
            records.add(record);
        }
        return records;
    }

    private static String mostWantedJob(List<Map<String, String>> records) {
        return records.stream()
                .collect(Collectors.groupingBy(row -> row.get("Position"), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    private static double averageExperience(List<Map<String, String>> records) {
        return records.stream()
                .mapToInt(row -> Integer.parseInt(row.getOrDefault("Experience", "0")))
                .average()
                .orElse(0.0);
    }

    private static void printRecords(List<Map<String, String>> records) {
        if (records.isEmpty()) {
            System.out.println("No matching records.");
            return;
        }
        System.out.println("\n--- Records ---");
        for (Map<String, String> row : records) {
            row.forEach((key, value) -> System.out.println(key + ": " + value));
            System.out.println("---------------");
        }
    }

    private static String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static String[] parseCsvLine(String line) {
        List<String> columns = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    columns.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        columns.add(current.toString());
        return columns.toArray(new String[0]);
    }
}
        