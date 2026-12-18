import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;

public class Main {
    private static final Library library = new Library();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        
        try {
            library.loadData();
            System.out.println("Library data loaded successfully.");
        } catch (IOException e) {
            System.out.println("Warning: Could not load saved data (" + e.getMessage() + "). Starting fresh.");
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Select an option: ");

            switch (choice) {
                case 1 -> handleAddBook();
                case 2 -> handleRemoveBook();
                case 3 -> handleUpdateBook();
                case 4 -> handleListBooks();
                case 5 -> handleSearchBooks();
                case 6 -> handleRegisterMember();
                case 7 -> handleListMembers();
                case 8 -> handleBorrowBook();
                case 9 -> handleReturnBook();
                case 10 -> handleListMemberBorrowedBooks();
                case 11 -> handleConcurrentBorrowSimulation();
                case 12 -> handleSaveData();
                case 0 -> {
                    handleSaveData();
                    System.out.println("Exiting Library Automation System. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please select between 0 and 12.");
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n================ LIBRARY AUTOMATION SYSTEM ================");
        System.out.println("1.  Add Book");
        System.out.println("2.  Remove Book");
        System.out.println("3.  Update Book");
        System.out.println("4.  List All Books");
        System.out.println("5.  Search Books (by Title or Author)");
        System.out.println("6.  Register New Member");
        System.out.println("7.  List All Members");
        System.out.println("8.  Borrow Book");
        System.out.println("9.  Return Book");
        System.out.println("10. List Borrowed Books of a Member");
        System.out.println("11. [BONUS] Simulate Concurrent Borrowing (Multi-Threading)");
        System.out.println("12. Save Data to Files");
        System.out.println("0.  Save and Exit");
        System.out.println("===========================================================");
    }

    

    private static void handleAddBook() {
        try {
            String id = readNonEmptyString("Book ID (e.g., B001): ");
            String title = readNonEmptyString("Title: ");
            String author = readNonEmptyString("Author: ");
            int year = readInt("Publication Year: ");

            library.addBook(id, title, author, year);
            System.out.println("Book added successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleRemoveBook() {
        try {
            String bookId = readNonEmptyString("Book ID to remove: ");
            library.removeBook(bookId);
            System.out.println("Book removed successfully.");
        } catch (BookNotFoundException | BookNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleUpdateBook() {
        try {
            String bookId = readNonEmptyString("Book ID to update: ");
            String newTitle = readNonEmptyString("New Title: ");
            String newAuthor = readNonEmptyString("New Author: ");
            int newYear = readInt("New Publication Year: ");

            library.updateBook(bookId, newTitle, newAuthor, newYear);
            System.out.println("Book updated successfully.");
        } catch (BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleListBooks() {
        List<Book> books = library.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books in the library.");
            return;
        }
        System.out.println("\n--- All Books ---");
        for (Book book : books) {
            System.out.println(book);
        }
    }

    private static void handleSearchBooks() {
        String keyword = readNonEmptyString("Enter title or author keyword: ");
        List<Book> results = library.searchBooks(keyword);

        if (results.isEmpty()) {
            System.out.println("No books matched '" + keyword + "'.");
            return;
        }
        System.out.println("\n--- Search Results ---");
        for (Book book : results) {
            System.out.println(book);
        }
    }

    

    private static void handleRegisterMember() {
        try {
            String id = readNonEmptyString("Member ID (e.g., M001): ");
            String name = readNonEmptyString("Full Name: ");
            String email = readNonEmptyString("Email: ");
            System.out.println("Member Type: [1] Student (Limit: 3)  [2] Academic (Limit: 5)");
            int typeChoice = readInt("Select type (1 or 2): ");

            Member member;
            if (typeChoice == 1) {
                member = new StudentMember(id, name, email);
            } else if (typeChoice == 2) {
                member = new AcademicMember(id, name, email);
            } else {
                System.out.println("Invalid member type selection.");
                return;
            }

            library.registerMember(member);
            System.out.println("Member registered successfully: " + member);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleListMembers() {
        List<Member> members = library.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("No registered members.");
            return;
        }
        System.out.println("\n--- All Members ---");
        for (Member member : members) {
            System.out.println(member);
        }
    }

    

    private static void handleBorrowBook() {
        try {
            String memberId = readNonEmptyString("Member ID: ");
            String bookId = readNonEmptyString("Book ID: ");

            library.borrowBook(memberId, bookId);
            System.out.println("Book '" + bookId + "' successfully borrowed by member '" + memberId + "'.");
        } catch (MemberNotFoundException | BookNotFoundException |
                 BookNotAvailableException | BorrowLimitExceededException e) {
            System.out.println("Borrow Failed: " + e.getMessage());
        }
    }

    private static void handleReturnBook() {
        try {
            String memberId = readNonEmptyString("Member ID: ");
            String bookId = readNonEmptyString("Book ID: ");

            library.returnBook(memberId, bookId);
            System.out.println("Book '" + bookId + "' returned successfully.");
        } catch (MemberNotFoundException | BookNotFoundException | IllegalStateException e) {
            System.out.println("Return Failed: " + e.getMessage());
        }
    }

    private static void handleListMemberBorrowedBooks() {
        try {
            String memberId = readNonEmptyString("Member ID: ");
            List<Book> borrowedBooks = library.getBorrowedBooksByMember(memberId);

            if (borrowedBooks.isEmpty()) {
                System.out.println("Member '" + memberId + "' has no borrowed books.");
                return;
            }
            System.out.println("\n--- Borrowed Books for Member " + memberId + " ---");
            for (Book book : borrowedBooks) {
                System.out.println(book);
            }
        } catch (MemberNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    

    private static void handleConcurrentBorrowSimulation() {
        System.out.println("\n--- Concurrent Borrowing Simulation ---");
        System.out.println("Two members will attempt to borrow the SAME book at the exact same millisecond.");
        String bookId = readNonEmptyString("Target Book ID (must be available): ");
        String member1Id = readNonEmptyString("First Member ID: ");
        String member2Id = readNonEmptyString("Second Member ID: ");

        
        CountDownLatch startGate = new CountDownLatch(1);

        Runnable task1 = () -> attemptConcurrentBorrow(member1Id, bookId, startGate);
        Runnable task2 = () -> attemptConcurrentBorrow(member2Id, bookId, startGate);

        Thread thread1 = new Thread(task1, "Thread-" + member1Id);
        Thread thread2 = new Thread(task2, "Thread-" + member2Id);

        thread1.start();
        thread2.start();

        System.out.println("Releasing both threads simultaneously...");
        startGate.countDown();

        try {
            
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Simulation interrupted.");
        }
        System.out.println("--- Simulation Finished ---");
    }

    private static void attemptConcurrentBorrow(String memberId, String bookId, CountDownLatch startGate) {
        try {
            startGate.await(); // Baslangic sinyalini bekle
            library.borrowBook(memberId, bookId);
            System.out.println("[" + Thread.currentThread().getName() + "] SUCCESS: Borrowed book '" + bookId + "'.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.out.println("[" + Thread.currentThread().getName() + "] BLOCKED: " + e.getMessage());
        }
    }

    

    private static void handleSaveData() {
        try {
            library.saveData();
            System.out.println("All books and members saved to data/ folder.");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }
}