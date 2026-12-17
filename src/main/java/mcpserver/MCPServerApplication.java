
package mcpserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"mcpserver", "utils"})
public class MCPServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(
            MCPServerApplication.class, args
        );
    }
}
