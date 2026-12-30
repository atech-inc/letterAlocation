package com.abegyi.Letter_Allocation.repository;

import com.abegyi.Letter_Allocation.entity.ReferenceCounter;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReferenceCounterRepository extends JpaRepository<ReferenceCounter, String> {}
