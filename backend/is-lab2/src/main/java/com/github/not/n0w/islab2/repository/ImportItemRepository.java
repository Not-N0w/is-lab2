package com.github.not.n0w.islab2.repository;

import com.github.not.n0w.islab2.model.core.ImportItem;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImportItemRepository extends CrudRepository<ImportItem, Integer> {
    List<ImportItem> findAllByUser_Id(Integer id);
}
