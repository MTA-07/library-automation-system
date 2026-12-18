import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class FileManager {
    private static final String DATA_DIR = "data";
    private static final String BOOKS_FILE = DATA_DIR + File.separator + "books.txt";
    private static final String MEMBERS_FILE = DATA_DIR + File.separator + "members.txt";
    private static final String DELIMITER = "|";
    private static final String EMPTY_MARKER = "NONE";

    private void ensureDataDirectoryExists() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private String sanitize(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(DELIMITER, "-").trim();
    }

    public void saveBooks(List<Book> books) throws IOException {
        ensureDataDirectoryExists();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BOOKS_FILE))) {
            for (Book book : books) {
                String borrowedBy = (book.getBorrowedByMemberId() == null)
                        ? EMPTY_MARKER
                        : book.getBorrowedByMemberId();

                String line = String.join(DELIMITER,
                        sanitize(book.getId()),
                        sanitize(book.getTitle()),
                        sanitize(book.getAuthor()),
                        String.valueOf(book.getPublicationYear()),
                        String.valueOf(book.isAvailable()),
                        borrowedBy
                );
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public void loadBooks(Repository<Book> bookRepository) throws IOException {
        File file = new File(BOOKS_FILE);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);
                if (parts.length != 6) {
                    continue;
                }

                String id = parts[0];
                String title = parts[1];
                String author = parts[2];
                int year = Integer.parseInt(parts[3]);
                boolean available = Boolean.parseBoolean(parts[4]);
                String borrowedBy = parts[5].equals(EMPTY_MARKER) ? null : parts[5];

                Book book = new Book(id, title, author, year, available, borrowedBy);
                bookRepository.add(id, book);
            }
        }
    }

    public void saveMembers(List<Member> members) throws IOException {
        ensureDataDirectoryExists();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MEMBERS_FILE))) {
            for (Member member : members) {
                List<String> borrowedIds = member.getBorrowedBookIds();
                String borrowedData = borrowedIds.isEmpty()
                        ? EMPTY_MARKER
                        : String.join(",", borrowedIds);

                String line = String.join(DELIMITER,
                        member.getMemberType(),
                        sanitize(member.getId()),
                        sanitize(member.getName()),
                        sanitize(member.getEmail()),
                        borrowedData
                );
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public void loadMembers(Repository<Member> memberRepository) throws IOException {
        File file = new File(MEMBERS_FILE);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);
                if (parts.length != 5) {
                    continue;
                }

                String type = parts[0];
                String id = parts[1];
                String name = parts[2];
                String email = parts[3];
                String borrowedData = parts[4];

                
                Member member = "ACADEMIC".equals(type)
                        ? new AcademicMember(id, name, email)
                        : new StudentMember(id, name, email);

                if (!borrowedData.equals(EMPTY_MARKER) && !borrowedData.isEmpty()) {
                    for (String bookId : borrowedData.split(",")) {
                        member.loadBorrowedBook(bookId);
                    }
                }

                memberRepository.add(id, member);
            }
        }
    }
}