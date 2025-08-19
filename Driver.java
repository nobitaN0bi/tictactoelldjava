import java.util.*;

public class Driver {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter dataset file name (e.g., data.csv): ");
        String fileName = scanner.nextLine();
        DatasetReader reader = new DatasetReader(fileName);
        reader.readBooks();

        while (true) {
            System.out.println("\nSelect a task:");
            System.out.println("1. Total number of books by an author");
            System.out.println("2. All authors in the dataset");
            System.out.println("3. Names of all the books by an author");
            System.out.println("4. Classify with a user rating");
            System.out.println("5. Price of all the books by an author");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    System.out.print("Enter author name: ");
                    String author1 = scanner.nextLine();
                    System.out.println("Total books by " + author1 + ": " + reader.getTotalBooksByAuthor(author1));
                    break;
                case 2:
                    System.out.println("All authors:");
                    for (String author : reader.getAllAuthors()) {
                        System.out.println(author);
                    }
                    break;
                case 3:
                    System.out.print("Enter author name: ");
                    String author2 = scanner.nextLine();
                    List<Book> booksByAuthor = reader.getBooksByAuthor(author2);
                    if (booksByAuthor.isEmpty()) {
                        System.out.println("No books found for this author.");
                    } else {
                        for (Book book : booksByAuthor) {
                            book.printDetails();
                        }
                    }
                    break;
                case 4:
                    System.out.print("Enter user rating (e.g., 4.7): ");
                    double rating = Double.parseDouble(scanner.nextLine());
                    List<Book> booksByRating = reader.getBooksByRating(rating);
                    if (booksByRating.isEmpty()) {
                        System.out.println("No books found with this rating.");
                    } else {
                        for (Book book : booksByRating) {
                            book.printDetails();
                        }
                    }
                    break;
                case 5:
                    System.out.print("Enter author name: ");
                    String author3 = scanner.nextLine();
                    reader.printBookPricesByAuthor(author3);
                    break;
                case 0:
                    System.out.println("Exiting.");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
