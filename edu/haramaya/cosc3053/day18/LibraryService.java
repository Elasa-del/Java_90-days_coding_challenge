package edu.haramaya.cosc3053.day18;

import java.util.*;
import java.util.stream.Collectors;

public class LibraryService {
    private final Map<String, Book> catalog = new HashMap<>();
    private final Map<String, Member> members = new HashMap<>();

    public Book registerBook(String title, String author, String category) throws DuplicateBookException {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Book Title must not be blank.");
        }
        String cleanTitle = title.trim();
        String cleanAuthor = (author == null || author.isBlank()) ? "Unknown" : author.trim();

        boolean alreadyExists = catalog.values().stream()
                .anyMatch(b -> b.getTitle().equalsIgnoreCase(cleanTitle) &&
                        b.getAuthor().equalsIgnoreCase(cleanAuthor));

        if (alreadyExists) {
            throw new DuplicateBookException("'" + cleanTitle + "' by " + cleanAuthor + " is already in the catalog.");
        }

        Book newBook = new Book(cleanTitle, cleanAuthor, category);
        catalog.put(newBook.getIsbn(), newBook);
        return newBook;
    }

    public Member registerMember(String name, String department) {
        Member newMember = new Member(name, department);
        members.put(newMember.getMemberId(), newMember);
        return newMember;
    }

    public List<Book> searchBooks(String query) {
        String lowerQuery = query.trim().toLowerCase();
        return catalog.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lowerQuery) ||
                        b.getAuthor().toLowerCase().contains(lowerQuery) ||
                        b.getCategory().toLowerCase().contains(lowerQuery))
                .sorted(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    public List<Book> getAvailableBooks() {
        return catalog.values().stream()
                .filter(Book::isAvailable)
                .sorted(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    public Map<String, Long> getCategoryAnalytics() {
        return catalog.values().stream()
                .collect(Collectors.groupingBy(Book::getCategory, Collectors.counting()));
    }

    public void borrowBook(String memberId, String isbn)
            throws MemberNotFoundException, BookNotFoundException, BookUnavailableException, BorrowLimitExceededException {
        Member member = members.get(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member ID '" + memberId + "' not found.");
        }

        Book book = catalog.get(isbn);
        if (book == null) {
            throw new BookNotFoundException("Book ISBN '" + isbn + "' not found.");
        }

        if (!book.isAvailable()) {
            throw new BookUnavailableException("'" + book.getTitle() + "' is currently checked out.");
        }

        if (!member.canBorrow()) {
            throw new BorrowLimitExceededException(member.getName() + " reached the max limit of " + Member.MAX_BORROW_LIMIT + " books.");
        }

        book.markBorrowed(memberId);
        member.addBorrowedBook(isbn);
    }

    public void returnBook(String isbn) throws BookNotFoundException, BookUnavailableException {
        Book book = catalog.get(isbn);
        if (book == null) {
            throw new BookNotFoundException("Book ISBN '" + isbn + "' not found.");
        }

        if (book.isAvailable()) {
            throw new BookUnavailableException("'" + book.getTitle() + "' is not currently borrowed.");
        }

        String memberId = book.getBorrowedByMemberId();
        if (memberId != null && members.containsKey(memberId)) {
            members.get(memberId).removeBorrowedBook(isbn);
        }
        book.markReturned();
    }

    public Collection<Book> getAllBooks() {
        return Collections.unmodifiableCollection(catalog.values());
    }

    public Collection<Member> getAllMembers() {
        return Collections.unmodifiableCollection(members.values());
    }
}
