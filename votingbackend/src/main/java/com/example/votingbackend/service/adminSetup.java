import com.example.votingbackend.model.Admin;
import com.example.votingbackend.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class adminSetup implements CommandLineRunner {

    @Autowired
    private AdminRepository adminRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) throws Exception {
        if(adminRepository.findByUsername("Mansi12").isEmpty()) {
            Admin admin = new Admin();
            admin.setUsername("Mansi12");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("4444")); // Hash the password
            adminRepository.save(admin);
            System.out.println("Admin created!");
        }
    }
}
