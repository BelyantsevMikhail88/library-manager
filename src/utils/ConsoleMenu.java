package utils;

import models.Book;
import services.BookManager;
import services.FileService;

import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private BookManager bookManager;
    private FileService fileService;
    private Scanner scanner;

    public ConsoleMenu() {
        this.bookManager = new BookManager();
        this.fileService = new FileService();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println(" Добро пожаловать в Библиотечный Менеджер!");

        while (true) {
            printMenu();
            int choice = getChoice();
            if (choice == 0) {
                System.out.println(" До свидания!");
                break;
            }
            processChoice(choice);
        }
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n" + "═".repeat(50));
        System.out.println(" БИБЛИОТЕЧНЫЙ МЕНЕДЖЕР (книг: " + bookManager.getBookCount() + ")");
        System.out.println("═".repeat(50));
        System.out.println("1.  Добавить книгу");
        System.out.println("2.  Редактировать книгу");
        System.out.println("3.  Список всех книг");
        System.out.println("4.  Найти книгу");
        System.out.println("5.  Сохранить в файл");
        System.out.println("6.  Загрузить из файла");
        System.out.println("0.  Выход");
        System.out.print(" Выберите действие: ");
    }

    private int getChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void processChoice(int choice) {
        switch (choice) {
            case 1 -> addBook();
            case 2 -> editBook();
            case 3 -> showAllBooks();
            case 4 -> searchBooks();
            case 5 -> saveToFile();
            case 6 -> loadFromFile();
            default -> System.out.println(" Неверный выбор! Попробуйте снова.");
        }
    }

    private void addBook() {
        System.out.println("\n---  ДОБАВЛЕНИЕ КНИГИ ---");

        System.out.print("Введите ID книги: ");
        String id = scanner.nextLine().trim();

        if (bookManager.findBookById(id) != null) {
            System.out.println(" Книга с таким ID уже существует!");
            return;
        }

        System.out.print("Введите название: ");
        String title = scanner.nextLine().trim();
        System.out.print("Введите автора: ");
        String author = scanner.nextLine().trim();
        System.out.print("Введите жанр: ");
        String genre = scanner.nextLine().trim();

        int year = 0;
        while (true) {
            System.out.print("Введите год издания: ");
            try {
                year = Integer.parseInt(scanner.nextLine());
                if (year > 1500 && year <= java.time.Year.now().getValue()) {
                    break;
                } else {
                    System.out.println(" Неверный год! Введите корректный год.");
                }
            } catch (NumberFormatException e) {
                System.out.println(" Ошибка! Введите число для года.");
            }
        }

        Book book = new Book(id, title, author, genre, year);
        if (bookManager.addBook(book)) {
            System.out.println(" Книга успешно добавлена!");
        }
    }

    private void editBook() {
        System.out.println("\n--- ️ РЕДАКТИРОВАНИЕ КНИГИ ---");
        System.out.print("Введите ID книги для редактирования: ");
        String id = scanner.nextLine();

        Book existing = bookManager.findBookById(id);
        if (existing == null) {
            System.out.println(" Книга с ID '" + id + "' не найдена!");
            return;
        }

        System.out.println(" Найдена книга: " + existing);
        System.out.println("Введите новые данные (Enter - оставить текущее):");

        System.out.print("Новое название: ");
        String title = scanner.nextLine();
        System.out.print("Новый автор: ");
        String author = scanner.nextLine();
        System.out.print("Новый жанр: ");
        String genre = scanner.nextLine();

        Book updated = new Book();
        updated.setId(id);
        updated.setTitle(title.isEmpty() ? existing.getTitle() : title);
        updated.setAuthor(author.isEmpty() ? existing.getAuthor() : author);
        updated.setGenre(genre.isEmpty() ? existing.getGenre() : genre);
        updated.setYear(existing.getYear()); // Год пока не меняем
        updated.setAvailable(existing.isAvailable());

        if (bookManager.updateBook(id, updated)) {
            System.out.println(" Книга успешно обновлена!");
        } else {
            System.out.println(" Ошибка при обновлении книги!");
        }
    }

    private void showAllBooks() {
        System.out.println("\n---  СПИСОК ВСЕХ КНИГ ---");
        List<Book> books = bookManager.getAllBooks();
        if (books.isEmpty()) {
            System.out.println(" В библиотеке нет книг.");
        } else {
            System.out.println("Всего книг: " + books.size());
            System.out.println("-".repeat(100));
            books.forEach(System.out::println);
        }
    }

    private void searchBooks() {
        System.out.println("\n---  ПОИСК КНИГ ---");
        System.out.print("Введите название, автора, жанр или ID для поиска: ");
        String query = scanner.nextLine();

        List<Book> results = bookManager.searchBooks(query);
        if (results.isEmpty()) {
            System.out.println(" Книги по запросу '" + query + "' не найдены.");
        } else {
            System.out.println(" Найдено книг: " + results.size());
            System.out.println("-".repeat(100));
            results.forEach(System.out::println);
        }
    }

    private void saveToFile() {
        System.out.println("\n---  СОХРАНЕНИЕ В ФАЙЛ ---");
        System.out.print("Введите имя файла (например: data/library.dat): ");
        String filename = scanner.nextLine();

        if (bookManager.getBookCount() == 0) {
            System.out.println(" Нет данных для сохранения!");
            return;
        }

        fileService.saveToFile(bookManager.getAllBooks(), filename);
    }

    private void loadFromFile() {
        System.out.println("\n---  ЗАГРУЗКА ИЗ ФАЙЛА ---");
        System.out.print("Введите имя файла (например: data/library.dat): ");
        String filename = scanner.nextLine();

        List<Book> loadedBooks = fileService.loadFromFile(filename);
        if (!loadedBooks.isEmpty()) {
            // Создаем новый менеджер с загруженными книгами
            bookManager = new BookManager();
            loadedBooks.forEach(bookManager::addBook);
            System.out.println(" Данные успешно загружены! Загружено книг: " + loadedBooks.size());
        }
    }
}