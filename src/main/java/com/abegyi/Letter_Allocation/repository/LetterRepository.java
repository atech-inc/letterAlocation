package com.abegyi.Letter_Allocation.repository;

import com.abegyi.Letter_Allocation.entity.Letter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LetterRepository extends JpaRepository<Letter, Integer> {
    List<Letter> findByPersonPersonId(Integer personId);
    void deleteByPersonPersonId(Integer personId);
}
