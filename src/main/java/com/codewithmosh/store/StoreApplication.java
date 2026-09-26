package com.codewithmosh.store;

import com.codewithmosh.store.repositories.UserRepository;
import com.codewithmosh.store.services.ProductService;
import com.codewithmosh.store.services.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class StoreApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(StoreApplication.class, args);
        UserRepository userRepository = context.getBean(UserRepository.class);
        //User user = User.builder().name("John Doe").email("john.doe@domain.com").password("john**123").build();

//        User user = userRepository.findById(4).orElseThrow(RuntimeException::new);
//        System.out.println(user.getEmail());

        //userRepository.deleteById(4);

        UserService userService = context.getBean(UserService.class);
        //userService.deleteAddress();

        ProductService categoryService = context.getBean(ProductService.class);
        categoryService.testQuery();
    }

}
