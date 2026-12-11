package com.example.bank.dao;

import com.example.bank.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface UserRepository extends JpaRepository<User, Long> {
    @Query(
            "select distinct u from User u " +
                    "left join EmailData e on e.user = u " +
                    "left join PhoneData p on p.user = u " +
                    "where (:dob is null or u.dateOfBirth > :dob) " +
                    "and (:name is null or lower(u.name) like lower(concat(:name, '%'))) " +
                    "and (:email is null or e.email = :email) " +
                    "and (:phone is null or p.phone = :phone)"
    )
    Page<User> search(
            @Param("dob") LocalDate dob,
            @Param("name") String name,
            @Param("email") String email,
            @Param("phone") String phone,
            Pageable pageable
    );
}
