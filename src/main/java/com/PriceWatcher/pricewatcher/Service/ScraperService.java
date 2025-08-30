package com.PriceWatcher.pricewatcher.Service;

import com.PriceWatcher.pricewatcher.Models.*;
import com.PriceWatcher.pricewatcher.Repository.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Random;

@Service
public class ScraperService {
    private final ProductWatchRepository productRepo;
    private final PriceRecordRepository priceRepo;

    public ScraperService(ProductWatchRepository p, PriceRecordRepository r) {
        this.productRepo = p;
        this.priceRepo = r;
    }

    @Scheduled(fixedDelayString = "${scraper.delay:600000}") // по умолчанию 10 минут
    public void runAll() {
        List<ProductWatch> items = productRepo.findAll();
        for (ProductWatch pw : items) {
            try {
                checkOne(pw);
                Thread.sleep(500 + new Random().nextInt(1000)); // politeness
            } catch (Exception e) {
                // логируй, не ломай цикл
                e.printStackTrace();
            }
        }
    }

    // Можно сделать public для тестирования через контроллер
    private void checkOne(ProductWatch pw) throws IOException {
        Document doc = Jsoup.connect(pw.getUrl())
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .referrer("https://www.google.com")
                .timeout(15000)
                .get();

        Elements elems = doc.select(pw.getPriceSelector());
        if (elems.isEmpty()) return;
        String raw = elems.first().text();
        Double price = parsePrice(raw);
        if (price == null) return;

        PriceRecord rec = new PriceRecord();
        rec.setProduct(pw);
        rec.setPrice(price);
        rec.setCheckedAt(Instant.now());
        priceRepo.save(rec);

        if (pw.getTargetPrice() != null && price <= pw.getTargetPrice() && !pw.isNotified()) {
            // TODO: уведомление (Telegram/email)
            pw.setNotified(true);
            productRepo.save(pw);
        } else if (pw.getTargetPrice() != null && price > pw.getTargetPrice()) {
            if (pw.isNotified()) {
                pw.setNotified(false);
                productRepo.save(pw);
            }
        }
    }

    private Double parsePrice(String txt) {
        String dig = txt.replaceAll("[^0-9,\\.]", "").replace(",", ".");
        try { return Double.parseDouble(dig); } catch (Exception e) { return null; }
    }
}

