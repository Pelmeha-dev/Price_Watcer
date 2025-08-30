package com.PriceWatcher.pricewatcher.Repository;

import com.PriceWatcher.pricewatcher.Models.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PriceRecordRepository extends JpaRepository<PriceRecord, Long> {
    List<PriceRecord> findByProductOrderByCheckedAtDesc(ProductWatch product);
}

