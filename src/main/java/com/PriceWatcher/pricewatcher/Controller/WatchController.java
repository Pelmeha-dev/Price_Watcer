package com.PriceWatcher.pricewatcher.Controller;

import com.PriceWatcher.pricewatcher.Repository.ProductWatchRepository;
import org.springframework.web.bind.annotation.*;
import com.PriceWatcher.pricewatcher.Models.*;

import java.util.List;

@RestController
@RequestMapping("/api/watches")
public class WatchController {
    private final ProductWatchRepository repo;
    public WatchController(ProductWatchRepository repo) { this.repo = repo; }

    @GetMapping
    public List<ProductWatch> all() { return repo.findAll(); }

    @PostMapping
    public ProductWatch add(@RequestBody ProductWatch p) { return repo.save(p); }

    @DeleteMapping("/{id}") public void del(@PathVariable Long id) { repo.deleteById(id); }
}
