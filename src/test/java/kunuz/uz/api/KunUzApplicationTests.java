package kunuz.uz.api;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootTest
@Slf4j
public class KunUzApplicationTests {

    @Autowired
    public BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();


    @Test
    void main() {
        if (encoder.matches("12345","$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy")){
            System.out.println("helloo mello");
            log.warn("hellow mellow");
        }
    }

}
