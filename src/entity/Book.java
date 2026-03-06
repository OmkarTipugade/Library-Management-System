package entity;

public class Book {
    private String title;
    private String author;
    private String isbn;
    private int year;
    private int totalCopies;
    private int availableCopies;
    private String genre;  // e.g. "Fiction", "Science", "History"

    public Book(String title, String author, String isbn, int year, int totalCopies, int availableCopies, String genre) {
        this.title           = title;
        this.author          = author;
        this.isbn            = isbn;
        this.year            = year;
        this.totalCopies     = totalCopies;
        this.availableCopies = availableCopies;
        this.genre           = genre;
    }

    /** Backwards-compatible constructor (defaults genre to "General"). */
    public Book(String title, String author, String isbn, int year, int totalCopies, int availableCopies) {
        this(title, author, isbn, year, totalCopies, availableCopies, "General");
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    @Override
    public String toString() {
        return "Book [title=" + title + ", author=" + author + ", isbn=" + isbn + ", year=" + year
                + ", genre=" + genre
                + ", totalCopies=" + totalCopies + ", availableCopies=" + availableCopies + "]";
    }
}
