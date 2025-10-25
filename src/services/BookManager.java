package services;

import models.Book;
import java.util.*;
import java.util.stream.Collectors;

public class BookManager {
    private List<Book> books;

    public BookManager() {
        this.books = new ArrayList<>();
    }

    // Добавить книгу
    public boolean addBook(Book book) {
        if (findBookById(book.getId()) != null) {
            return false; // книга с таким ID уже существует
        }
        return books.add(book);
    }

    // Редактировать книгу
    public boolean updateBook(String id, Book updatedBook) {
        Book existing = findBookById(id);
        if (existing != null) {
            existing.setTitle(updatedBook.getTitle());
            existing.setAuthor(updatedBook.getAuthor());
            existing.setGenre(updatedBook.getGenre());
            existing.setYear(updatedBook.getYear());
            existing.setAvailable(updatedBook.isAvailable());
            return true;
        }
        return false;
    }

    // Найти книгу по ID
    public Book findBookById(String id) {
        return books.stream()
                .filter(book -> book.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    // Поиск по различным атрибутам
    public List<Book> searchBooks(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String searchQuery = query.toLowerCase();
        return books.stream()
                .filter(book -> book.getTitle().toLowerCase().contains(searchQuery) ||
                        book.getAuthor().toLowerCase().contains(searchQuery) ||
                        book.getGenre().toLowerCase().contains(searchQuery) ||
                        book.getId().toLowerCase().contains(searchQuery))
                .collect(Collectors.toList());
    }

    // Получить все книги
    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    // Удалить книгу
    public boolean removeBook(String id) {
        return books.removeIf(book -> book.getId().equals(id));
    }

    // Получить количество книг
    public int getBookCount() {
        return books.size();
    }
}