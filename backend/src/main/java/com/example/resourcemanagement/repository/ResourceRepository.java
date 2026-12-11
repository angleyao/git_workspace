package com.example.resourcemanagement.repository;

import com.example.resourcemanagement.model.Resource;
import com.example.resourcemanagement.model.ResourceStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface ResourceRepository extends JpaRepository<Resource, Long>, JpaSpecificationExecutor<Resource> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    long countByStatus(ResourceStatus status);

    @Query("select coalesce(sum(r.quantity), 0) from Resource r")
    long sumQuantity();

    @Query("select r.category, count(r) from Resource r group by r.category order by count(r) desc, r.category")
    List<Object[]> countByCategory();
}
