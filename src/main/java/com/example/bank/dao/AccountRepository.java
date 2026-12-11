package com.example.bank.dao;

import com.example.bank.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a join fetch a.user where a.user.id=:userId")
    Optional<Account> findByUserIdForUpdate(@Param("userId") Long userId);

    @Query("select a.id from Account a order by a.id")
    List<Long> findAllAccountIds();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a join fetch a.user where a.id=:id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);
}
