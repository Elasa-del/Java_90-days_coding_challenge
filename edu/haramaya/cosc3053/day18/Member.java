package edu.haramaya.cosc3053.day18;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Member {
    private static int idCounter = 1001;
    public static final int MAX_BORROW_LIMIT = 3;

    private final String memberId;
    private final String name;
    private final String department;
    private final List<String> borrowedIsbns;

    public Member(String name, String department) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Member Name cannot be blank.");
        }
        this.memberId = "HU-" + (idCounter++);
        this.name = name.trim();
        this.department = (department == null || department.isBlank()) ? "General" : department.trim();
        this.borrowedIsbns = new ArrayList<>();
    }

    public boolean canBorrow() {
        return borrowedIsbns.size() < MAX_BORROW_LIMIT;
    }

    public void addBorrowedBook(String isbn) {
        borrowedIsbns.add(isbn);
    }

    public void removeBorrowedBook(String isbn) {
        borrowedIsbns.remove(isbn);
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public List<String> getBorrowedIsbns() { return Collections.unmodifiableList(borrowedIsbns); }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | Borrowed: %d/%d",
                memberId, name, department, borrowedIsbns.size(), MAX_BORROW_LIMIT);
    }
}
