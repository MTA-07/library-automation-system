import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Library {
    
    private final Repository<Book> bookRepository;
    private final Repository<Member> memberRepository;
    private final FileManager fileManager;

    public Library() {
        this.bookRepository = new InMemoryRepository<>();
        this.memberRepository = new InMemoryRepository<>();
        this.fileManager = new FileManager();
    }

    

    public void addBook(String id, String title, String author, int publicationYear) {
        if (bookRepository.exists(id)) {
            throw new IllegalArgumentException("A book with ID '" + id + "' already exists.");
        }
        Book book = new Book(id, title, author, publicationYear);
        bookRepository.add(id, book);
    }

    public void removeBook(String bookId) throws BookNotFoundException, BookNotAvailableException {
        Book book = bookRepository.findById(bookId);
        if (book == null) {
            throw new BookNotFoundException("Book with ID '" + bookId + "' not found.");
        }
        if (!book.isAvailable()) {
            throw new BookNotAvailableException("Cannot remove book '" + book.getTitle() + "' because it is currently borrowed.");
        }
        bookRepository.remove(bookId);
    }

    public void updateBook(String bookId, String newTitle, String newAuthor, int newYear) throws BookNotFoundException {
        Book book = bookRepository.findById(bookId);
        if (book == null) {
            throw new BookNotFoundException("Book with ID '" + bookId + "' not found.");
        }
        book.setTitle(newTitle);
        book.setAuthor(newAuthor);
        book.setPublicationYear(newYear);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> searchBooks(String keyword) {
        List<Book> results = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase().trim();

        for (Book book : bookRepository.findAll()) {
            boolean matchesTitle = book.getTitle().toLowerCase().contains(lowerKeyword);
            boolean matchesAuthor = book.getAuthor().toLowerCase().contains(lowerKeyword);
            if (matchesTitle || matchesAuthor) {
                results.add(book);
            }
        }
        return results;
    }

    

    public void registerMember(Member member) {
        if (memberRepository.exists(member.getId())) {
            throw new IllegalArgumentException("A member with ID '" + member.getId() + "' already exists.");
        }
        memberRepository.add(member.getId(), member);
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public List<Book> getBorrowedBooksByMember(String memberId) throws MemberNotFoundException {
        Member member = memberRepository.findById(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member with ID '" + memberId + "' not found.");
        }

        List<Book> borrowedBooks = new ArrayList<>();
        for (String bookId : member.getBorrowedBookIds()) {
            Book book = bookRepository.findById(bookId);
            if (book != null) {
                borrowedBooks.add(book);
            }
        }
        return borrowedBooks;
    }

    

    public synchronized void borrowBook(String memberId, String bookId)
            throws MemberNotFoundException, BookNotFoundException, BookNotAvailableException, BorrowLimitExceededException {

        Member member = memberRepository.findById(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member with ID '" + memberId + "' not found.");
        }

        Book book = bookRepository.findById(bookId);
        if (book == null) {
            throw new BookNotFoundException("Book with ID '" + bookId + "' not found.");
        }

        
        if (!book.isAvailable()) {
            throw new BookNotAvailableException("Book '" + book.getTitle() + "' (ID: " + bookId + ") is already borrowed.");
        }

        member.addBorrowedBook(bookId);
        book.borrowItem(memberId);
    }

    public synchronized void returnBook(String memberId, String bookId)
            throws MemberNotFoundException, BookNotFoundException {

        Member member = memberRepository.findById(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member with ID '" + memberId + "' not found.");
        }

        Book book = bookRepository.findById(bookId);
        if (book == null) {
            throw new BookNotFoundException("Book with ID '" + bookId + "' not found.");
        }

        if (book.isAvailable() || !memberId.equals(book.getBorrowedByMemberId())) {
            throw new IllegalStateException("Book '" + book.getTitle() + "' is not borrowed by member " + memberId + ".");
        }

        book.returnItem();
        member.removeBorrowedBook(bookId);
    }

    

    public void saveData() throws IOException {
        fileManager.saveBooks(bookRepository.findAll());
        fileManager.saveMembers(memberRepository.findAll());
    }

    public void loadData() throws IOException {
        fileManager.loadBooks(bookRepository);
        fileManager.loadMembers(memberRepository);
    }
}