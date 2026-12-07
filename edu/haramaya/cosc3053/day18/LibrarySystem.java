package edu.haramaya.cosc3053.day18;

import java.util.List;
import java.util.Scanner;

public class LibrarySystem {
    private static final LibraryService service = new LibraryService();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        seedData();
        int choice = -1;

        do {
            System.out.println("\n=== MILESTONE 1 CAPSTONE: LIBRARY MANAGEMENT SYSTEM ===");
            System.out.println("1. Book Registration ✅");
            System.out.println("2. Member Registration 👤");
            System.out.println("3. Stream API Search & Analytics ✅");
            System.out.println("4. Borrow / Return Invariants ✅");
            System.out.println("5. View Catalog & Members 📋");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine().trim());
                switch (choice) {
                    case 1 -> handleBookRegistration();
                    case 2 -> handleMemberRegistration();
                    case 3 -> handleSearch();
                    case 4 -> handleBorrowReturn();
                    case 5 -> handleViewAll();
                    case 0 -> System.out.println("Exiting... Great job completing Milestone 1!");
                    default -> System.out.println("❌ Invalid option. Choose 0–5.");
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter a valid number.");
            }
        } while (choice != 0);

        sc.close();
    }

    private static void handleBookRegistration() {
        try {
            System.out.print("Title: ");
            String title = sc.nextLine();
            System.out.print("Author: ");
            String author = sc.nextLine();
            System.out.print("Category: ");
            String category = sc.nextLine();

            Book created = service.registerBook(title, author, category);
            System.out.println("✅ Registered automatically with ID: " + created.getIsbn());
        } catch (DuplicateBookException | IllegalArgumentException e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private static void handleMemberRegistration() {
        try {
            System.out.print("Student/Member Name: ");
            String name = sc.nextLine();
            System.out.print("Department (e.g., Computer Science): ");
            String department = sc.nextLine();

            Member created = service.registerMember(name, department);
            System.out.println("✅ Member registered! Assigned ID: " + created.getMemberId());
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private static void handleSearch() {
        System.out.println("Category Breakdown (Stream Grouping): " + service.getCategoryAnalytics());
        System.out.print("Search keyword (Title/Author/Category): ");
        String query = sc.nextLine();

        List<Book> matches = service.searchBooks(query);
        if (matches.isEmpty()) {
            System.out.println("🔍 No matching books found.");
        } else {
            matches.forEach(System.out::println);
        }
    }

    private static void handleBorrowReturn() {
        System.out.print("Action ([B]orrow / [R]eturn): ");
        String action = sc.nextLine().trim().toUpperCase();

        try {
            if (action.equals("B")) {
                System.out.print("Member ID (e.g., HU-1001): ");
                String memberId = sc.nextLine().trim();
                System.out.print("Book ISBN (e.g., ISBN-1001): ");
                String isbn = sc.nextLine().trim();

                service.borrowBook(memberId, isbn);
                System.out.println("✅ Book borrowed successfully.");
            } else if (action.equals("R")) {
                System.out.print("Book ISBN (e.g., ISBN-1001): ");
                String isbn = sc.nextLine().trim();

                service.returnBook(isbn);
                System.out.println("✅ Book returned successfully.");
            } else {
                System.out.println("❌ Invalid action. Enter B or R.");
            }
        } catch (Exception e) {
            System.out.println("❌ Transaction Failed: " + e.getMessage());
        }
    }

    private static void handleViewAll() {
        System.out.println("\n--- 📚 Library Catalog ---");
        service.getAllBooks().forEach(System.out::println);

        System.out.println("\n--- 👥 Registered Members ---");
        service.getAllMembers().forEach(System.out::println);
    }

    private static void seedData() {
        try {
            service.registerBook("Effective Java", "Joshua Bloch", "Java");
            service.registerBook("Clean Code", "Robert C. Martin", "Software Engineering");
            service.registerBook("Java Concurrency in Practice", "Brian Goetz", "Java");
            service.registerMember("Abebe Kebede", "Computer Science");
            service.registerMember("Tigist Alemu", "Software Engineering");
        } catch (DuplicateBookException ignored) {}
    }
}
