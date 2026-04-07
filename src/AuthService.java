import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class AuthService {
    private final Path usersFile;

    public AuthService(String fileName) {
        this.usersFile = Path.of(fileName);
        ensureDefaultUser();
    }

    private void ensureDefaultUser() {
        if (Files.exists(usersFile)) {
            return;
        }
        try {
            Files.write(usersFile, List.of("admin,admin123"));
        } catch (IOException e) {
            System.out.println("Could not create users file: " + e.getMessage());
        }
    }

    public boolean login(String username, String password) {
        try {
            List<String> lines = Files.readAllLines(usersFile);
            for (String line : lines) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 2 && parts[0].equals(username) && parts[1].equals(password)) {
                    return true;
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read users file: " + e.getMessage());
        }
        return false;
    }
}
