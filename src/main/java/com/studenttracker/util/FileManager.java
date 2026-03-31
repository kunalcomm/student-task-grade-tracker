package com.studenttracker.util;

import com.studenttracker.model.Course;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Persists course data to disk using Java Object Serialization.
 * Demonstrates File I/O and Exception Handling.
 */
public class FileManager {

    private static final String DATA_DIR  = System.getProperty("user.home") + File.separator + ".studenttracker";
    private static final String DATA_FILE = DATA_DIR + File.separator + "courses.dat";

    /** Saves the list of courses to disk. */
    public static void save(List<Course> courses) throws IOException {
        Files.createDirectories(Paths.get(DATA_DIR));
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(DATA_FILE)))) {
            oos.writeObject(new ArrayList<>(courses));
        }
    }

    /** Loads the list of courses from disk. Returns empty list if no file exists. */
    @SuppressWarnings("unchecked")
    public static List<Course> load() throws IOException, ClassNotFoundException {
        File f = new File(DATA_FILE);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(f)))) {
            return (List<Course>) ois.readObject();
        }
    }

    /** Deletes saved data (used in tests or "reset" feature). */
    public static boolean deleteData() {
        return new File(DATA_FILE).delete();
    }

    public static String getDataFilePath() {
        return DATA_FILE;
    }
}
