package com.abegyi.Letter_Allocation.repository;

import com.abegyi.Letter_Allocation.entity.Letter;
import com.abegyi.Letter_Allocation.enums.LetterType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LetterRepository extends JpaRepository<Letter, Integer> {
    List<Letter> findByPersonPersonId(Integer personId);
    void deleteByPersonPersonId(Integer personId);
    Optional<Letter> findFirstByPersonPersonIdAndReferenceType(Integer personId, String referenceType);
    Optional<Letter> findFirstByPersonPersonIdAndLetterTypeAndReferenceType(
            Integer personId, LetterType letterType, String referenceType);
}
