package edu.haramaya.cosc3053.day18;

class BookNotFoundException extends Exception {
    public BookNotFoundException(String msg) { super(msg); }
}

class BookUnavailableException extends Exception {
    public BookUnavailableException(String msg) { super(msg); }
}

class DuplicateBookException extends Exception {
    public DuplicateBookException(String msg) { super(msg); }
}

class MemberNotFoundException extends Exception {
    public MemberNotFoundException(String msg) { super(msg); }
}

class BorrowLimitExceededException extends Exception {
    public BorrowLimitExceededException(String msg) { super(msg); }
}
