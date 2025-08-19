import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import com.opencsv.CSVReader;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import java.io.BufferedReader;

public class DatasetReader {
    private String filePath;
    private List<Book> books;
    private Map<String, List<Book>> authorToBooks;
    private Map<Double, List<Book>> ratingToBooks;

    public DatasetReader(String filePath) {
        this.filePath = filePath;
        this.books = new ArrayList<>();
        this.authorToBooks = new HashMap<>();
        this.ratingToBooks = new HashMap<>();
    }

    public List<Book> readBooks() {
        String fileType = getFileExtension(filePath);
        switch (fileType) {
            case "csv":
                readCSVWithOpenCSV();
                break;
            case "json":
                readJSON();
                break;
            default:
                System.err.println("Unsupported file type: " + fileType);
        }
        return books;
    }

    private void readCSVWithOpenCSV() {
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] values;
            reader.readNext(); 
            // Can also be done using BufferedReader manually by splitting lines but it won’t handle quoted fields,commas inside quotes,multi-line entries, or escape logic correctly.
            while ((values = reader.readNext()) != null) {
                try {
                    if (values.length >= 7) {
                        Book book = createBook(values);
                        books.add(book);
                        authorToBooks.computeIfAbsent(book.getAuthor(), k -> new ArrayList<>()).add(book);
                        ratingToBooks.computeIfAbsent(book.getUserRating(), k -> new ArrayList<>()).add(book);
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Error parsing line: " + Arrays.toString(values));
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }

    private void readJSON() {
        JSONParser parser = new JSONParser();
        try (FileReader fr = new FileReader(filePath)) {
            Object obj = parser.parse(fr);
            JSONArray bookList = (JSONArray) obj;
            for (Object o : bookList) {
                JSONObject bookObj = (JSONObject) o;
                try {
                    String title = ((String) bookObj.get("title")).trim();
                    String author = ((String) bookObj.get("author")).trim();
                    double userRating = Double.parseDouble(bookObj.get("userRating").toString());
                    int reviews = Integer.parseInt(bookObj.get("reviews").toString());
                    double price = Double.parseDouble(bookObj.get("price").toString());
                    int year = Integer.parseInt(bookObj.get("year").toString());
                    String genre = ((String) bookObj.get("genre")).trim();

                    Book book = new Book(title, author, userRating, reviews, price, year, genre);
                    books.add(book);
                    authorToBooks.computeIfAbsent(book.getAuthor(), k -> new ArrayList<>()).add(book);
                    ratingToBooks.computeIfAbsent(book.getUserRating(), k -> new ArrayList<>()).add(book);
                } catch (Exception e) {
                    System.err.println("Error parsing JSON object: " + bookObj);
                }
            }
        } catch (IOException | ParseException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
        }
    }



    private String getFileExtension(String filename) {
        int i = filename.lastIndexOf('.');
        if (i > 0) {
            return filename.substring(i+1).toLowerCase();
        }
        return "";
    }

    private Book createBook(String[] values) {
        String title = values[0].trim();
        String author = values[1].trim();
        double userRating = Double.parseDouble(values[2].trim());
        int reviews = Integer.parseInt(values[3].trim());
        double price = Double.parseDouble(values[4].trim());
        int year = Integer.parseInt(values[5].trim());
        String genre = values[6].trim();

        return new Book(title, author, userRating, reviews, price, year, genre);
    }

    // Helper methods for tasks
    public int getTotalBooksByAuthor(String author) {
        List<Book> list = authorToBooks.getOrDefault(author, Collections.emptyList());
        return list.size();
    }

    public List<String> getAllAuthors() {
        return new ArrayList<>(authorToBooks.keySet());
    }

    public List<Book> getBooksByAuthor(String author) {
        return authorToBooks.getOrDefault(author, Collections.emptyList());
    }

    public List<Book> getBooksByRating(double rating) {
        return ratingToBooks.getOrDefault(rating, Collections.emptyList());
    }

    public void printBookPricesByAuthor(String author) {
        List<Book> list = authorToBooks.getOrDefault(author, Collections.emptyList());
        for (Book book : list) {
            System.out.println(book.getTitle() + ": $" + book.getPrice());
        }
    }
}
