package com.codewithmosh.store.services;

import com.codewithmosh.store.entities.Address;
import com.codewithmosh.store.entities.Profile;
import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.repositories.AddressRepository;
import com.codewithmosh.store.repositories.ProfileRepository;
import com.codewithmosh.store.repositories.UserRepository;
import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
@Slf4j
public class UserService {
    private final UserRepository  userRepository;
    private final ProfileRepository profileRepository;
    private final EntityManager entityManager;
    private final AddressRepository addressRepository;

    @Transactional
    public void createUser() {

        User user = User.builder().name("john doe").email("john.doe@domain.com").password("john@doe").build();
        if(entityManager.contains(user)){
            log.info("Manager state");
        }else {
            log.info("Transient/Detached state");
        }
        userRepository.save(user);

        if(entityManager.contains(user)){
            log.info("Manager state");
        }else {
            log.info("Transient/Detached state");
        }
    }

    @Transactional
    public void getUserRelatedEntities(){
        //User user = userRepository.findById(1).orElseThrow(RuntimeException::new);
        Profile profile = profileRepository.findById(1L).orElseThrow(RuntimeException::new);
        User user = profile.getUser();
        System.out.println(profile.getBio());
        System.out.println(user.getEmail());
    }

    public void createProfile() {
        User user = userRepository.findById(1).orElseThrow(RuntimeException::new);
        Profile profile = new Profile();
        profile.setBio("new Bio");
        profile.setUser(user);
        profileRepository.save(profile);
    }

    @Transactional
    public void showAddress(){
        Address address = addressRepository.findById(3L).orElseThrow(RuntimeException::new);
        User user = address.getUser();
        System.out.println(address.getStreet());
        System.out.println(user.getEmail());
    }

    public void persistAddress(){
        Address address = Address
                .builder()
                .city("new City")
                .state("new State")
                .zip("new Zip")
                .street("new street")
                .build();

        User user = User.builder()
                .name("new one")
                .email("whatever")
                .password("whatever")
                .build();

        user.addAddress(address);

        userRepository.save(user);
    }

    @Transactional
    public void deleteUser(){
        //User user = userRepository.findById(1).orElseThrow(RuntimeException::new);
        //user.getProfile().setUser(null);
        userRepository.deleteById(1);

    }


    @Transactional
    public void deleteAddress() {
        User user = userRepository.findById(13).orElseThrow(RuntimeException::new);
        Address address = user.getAddresses().getFirst();
        user.removeAddress(address);
    }
}
