package com.codewithmosh.store.repositories;


import com.codewithmosh.store.entities.Profile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProfileRepository extends JpaRepository<Profile,Long> {

//    Add a derived query method in ProfileRepository to find all profiles where loyalty
//    points is greater than a given value

//    Modify the derived query method to sort results by the user’s email.

}
