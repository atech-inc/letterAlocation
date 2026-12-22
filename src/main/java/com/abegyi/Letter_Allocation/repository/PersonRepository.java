package com.abegyi.Letter_Allocation.repository;

import com.abegyi.Letter_Allocation.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, Integer> {
    Optional<Person> findByApprovedNumber(Integer approvedNumber);
    boolean existsByApprovedNumber(Integer approvedNumber);
    boolean existsByHouseNumberAllocated(String houseNumber);

    // for updates: is another person using this number?
    boolean existsByApprovedNumberAndPersonIdNot(Integer approvedNumber, Integer personId);
    boolean existsByHouseNumberAllocatedAndPersonIdNot(String houseNumber, Integer personId);


    // AI HELPED IN THIS ONE
    List<Person> findByApprovedNumberOrHouseNumberAllocatedIgnoreCaseOrOldAllocatedNumberIgnoreCase(
            Integer approved, String house, String oldHouse);

    List<Person> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String first, String last);
}
