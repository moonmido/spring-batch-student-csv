package com.Master_Batch.Master_Batch.Repositories;

import com.Master_Batch.Master_Batch.Models.MyStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepo extends JpaRepository<MyStudent,Integer> {
}
