package services;

import entity.Book;

import java.util.ArrayList;

public class BookServices {
    private static ArrayList<Book> books = new ArrayList<>();
    private ArrayList<Book> res = new ArrayList<>();

    public void printAllBooks() {
        for (Book book : res) {
            System.out.println(book);
        }
    }

    public void findBookByTitle(String title) {
        for (Book book : books) {
            if (book.getTitle().equals(title)) {
                res.add(book);
            }
        }
        printAllBooks();
    }

    public void findBookByAuthor(String author) {
        for (Book book : books) {
            if (book.getAuthor().equals(author)) {
                res.add(book);
            }
        }
        printAllBooks();
    }

    public void findBookByIsbn(String isbn) {
        for (Book book : books) {
            if (book.getIsbn().equals(isbn)) {
                res.add(book);
            }
        }
        printAllBooks();
    }

    public void findBookByYear(int year) {
        for (Book book : books) {
            if (book.getYear() == year) {
                res.add(book);
            }
        }
        printAllBooks();
    }
    
    public int getAvailableCopies(String isbn) {
        for (Book book : books) {
            if (book.getIsbn().equals(isbn)) {
                return book.getAvailableCopies();
            }
        }
        return -1;
    }

    public void updateAvailableCopies(String isbn, int availableCopies) {
        for (Book book : books) {
            if (book.getIsbn().equals(isbn)) {
                book.setAvailableCopies(availableCopies);
                break;
            }
        }
    }

    public int getBorrowedCopies(String isbn) {
        for (Book book : books) {
            if (book.getIsbn().equals(isbn)) {
                return book.getTotalCopies() - book.getAvailableCopies();
            }
        }
        return -1;
    }

    public void addBook(Book book) {
        books.add(book);
    }

    public void removeBook(Book book) {
        books.remove(book);
    }
}
