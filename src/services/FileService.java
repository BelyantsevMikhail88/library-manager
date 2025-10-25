package services;

import models.Book;
import java.io.*;
import java.util.List;

public class FileService {

    public void saveToFile(List<Book> books, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(books);
            System.out.println("✓ Данные успешно сохранены в файл: " + filename);
        } catch (IOException e) {
            System.out.println("✗ Ошибка при сохранении в файл: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public List<Book> loadFromFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("✗ Файл не существует: " + filename);
            return new java.util.ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            List<Book> loadedBooks = (List<Book>) ois.readObject();
            System.out.println("✓ Данные успешно загружены из файла: " + filename);
            return loadedBooks;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("✗ Ошибка при загрузке из файла: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }
}