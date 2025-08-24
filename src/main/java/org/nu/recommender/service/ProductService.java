package org.nu.recommender.service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.nu.recommender.model.Product;
import org.nu.recommender.dto.ProductPage;
import org.nu.recommender.repo.ProductRepository;
import org.nu.recommender.repo.ProductSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@AllArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    /*new*/

    // ProductService.java (add this alongside your existing methods)
    public List<Product> findRelatedSmart(String id, int limit) {
        Product anchor = productRepository.findById(id).orElseThrow();

        String category = anchor.getCategory();
        String gender   = anchor.getGender();
        String color    = anchor.getBaseColor();
        String season   = anchor.getSeason();

        // 1) Pull a broad neutral pool (no popularity-order) so we can re-rank fairly
        int poolSize = Math.max(200, limit * 20);

        Page<Product> poolPage = productRepository.candidatePoolByAttrs(
                id,
                nullIfBlank(category),
                nullIfBlank(gender),
                nullIfBlank(season),
                nullIfBlank(color),
                PageRequest.of(0, poolSize, Sort.by(Sort.Direction.DESC, "id"))
        );
        List<Product> pool = poolPage.getContent();
       /* List<Product> pool = productRepository.candidatePoolByAttrs(
                id, category, gender, color, season, poolSize
        );*/

        // 2) Score each candidate with interpretable signals
        double anchorPop = dn(anchor.getPopularityScore()); // Double → double

        // weights: downweight popularity if the anchor itself is low-pop
        final double wKB, wPop, wNov;
        if (anchorPop <= 3.0) {           // long-tail anchor → explore more
            wKB = 0.75; wPop = 0.05; wNov = 0.20;
        } else {
            wKB = 0.65; wPop = 0.15; wNov = 0.20;
        }

        double maxPop = pool.stream()
                .map(Product::getPopularityScore)
                .mapToDouble(ProductService::dn) // null-safe
                .max().orElse(1.0);

        List<Scored<Product>> scored = new ArrayList<>(pool.size());
        for (Product c : pool) {
            double kb  = kbMatch(anchor, c);                         // 0..1: color+gender+season (+category base)
            double pop = normPop(dn(c.getPopularityScore()), maxPop);// 0..1: log-normalized popularity
            double nov = novelty(anchorPop, dn(c.getPopularityScore())); // 0..1: bonus for less popular than anchor

            double score = wKB*kb + wPop*pop + wNov*nov;
            scored.add(new Scored<>(c, score));
        }

        // 3) Diversity (MMR) to avoid floods of same colour etc.
        List<Product> picked = mmrSelect(scored, anchor, limit, 0.75 /* lambda */);

        // 4) Small seeded shuffle so order isn’t static but stays stable during a day
        long seed = Math.abs(Objects.hash(id, java.time.LocalDate.now().getDayOfYear()));
        java.util.Collections.shuffle(picked, new java.util.Random(seed));

        return picked.subList(0, Math.min(limit, picked.size()));
    }

    /* ---------- helpers (paste below in ProductService) ---------- */

    // null-safe popularityScore (Double → double)
    private static double dn(Double v) { return v == null ? 0.0 : v; }

    // popularity normalization with doubles (log scale)
    private static double normPop(double pop, double maxPop) {
        return Math.log1p(Math.max(0.0, pop)) / Math.log1p(Math.max(1.0, maxPop));
    }

    // novelty: higher when candidate is less popular than anchor
    private static double novelty(double anchorPop, double candPop) {
        if (anchorPop <= 0.0) return candPop <= 0.0 ? 1.0 : 0.5;
        double ratio = candPop / (anchorPop + 1.0);
        if (ratio <= 0.5) return 1.0;
        if (ratio <= 1.0) return 0.8;
        if (ratio <= 2.0) return 0.4;
        return 0.2;
    }

    /** Knowledge-based / attribute fit: 0..1 (category base + color + gender + season). */
    private static double kbMatch(Product a, Product b) {
        double s = 0.0, w = 0.0;
        // category already filtered; still give a base signal
        s += 0.20; w += 0.20;

        if (eqIgnore(a.getBaseColor(), b.getBaseColor())) { s += 0.35; } w += 0.35;
        if (eq(a.getGender(), b.getGender()))               { s += 0.25; } w += 0.25;
        if (eqIgnore(a.getSeason(), b.getSeason()))         { s += 0.20; } w += 0.20;

        return w == 0.0 ? 0.0 : Math.min(1.0, s);
    }

    private static boolean eqIgnore(String x, String y) { return x != null && y != null && x.equalsIgnoreCase(y); }
    private static boolean eq(String x, String y)       { return x != null && y != null && x.equals(y); }

    /** Simple MMR to keep variety (avoid near-duplicates/same-colour floods). */
    private static List<Product> mmrSelect(List<Scored<Product>> cands, Product anchor, int k, double lambda) {
        List<Product> selected = new ArrayList<>();
        while (selected.size() < k && !cands.isEmpty()) {
            Scored<Product> best = null;
            double bestScore = Double.NEGATIVE_INFINITY;
            for (Scored<Product> cand : cands) {
                Product c = cand.item;
                double maxSim = 0.0;
                for (Product s : selected) {
                    // reuse kbMatch as a proxy for similarity
                    maxSim = Math.max(maxSim, kbMatch(anchor, s) * kbMatch(anchor, c));
                }
                // small penalty if we already have ≥2 of the same colour
                String col = c.getBaseColor() == null ? "" : c.getBaseColor().toLowerCase();
                long sameCol = selected.stream()
                        .filter(p -> (p.getBaseColor() == null ? "" : p.getBaseColor().toLowerCase()).equals(col))
                        .count();
                double colourPenalty = sameCol >= 2 ? 0.25 * sameCol : 0.0;

                double mmr = lambda * cand.score - (1 - lambda) * maxSim - colourPenalty;
                if (mmr > bestScore) { bestScore = mmr; best = cand; }
            }
            if (best == null) break;
            selected.add(best.item);
            cands.remove(best);
        }
        return selected;
    }

    private static final class Scored<T> {
        final T item; final double score;
        Scored(T i, double s) { this.item = i; this.score = s; }
    }

    private static String nullIfBlank(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }



    /*end of new*/

    public List<Product> findTop8ByCategoryAndIdNotOrderByPopularityScoreDesc(String id) {
        Product base = productRepository.findById(id).orElseThrow();
        return productRepository.findTop10ByCategoryAndIdNotOrderByPopularityScoreDesc(
                base.getCategory(), base.getId()
        );
    }


    public ProductPage findPaged(
            String q,
            String category,
            String color,
            String season,
            String description,
            String clothingSize,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sort
    ) {
        // normalize empties to null
        q = (q != null && !q.isBlank()) ? q.trim() : null;
        category = (category != null && !category.isBlank()) ? category : null;
        color = (color != null && !color.isBlank()) ? color : null;
        season = (season != null && !season.isBlank()) ? season : null;
        description = (description != null && !description.isBlank()) ? description : null;
        clothingSize = (clothingSize != null && !clothingSize.isBlank()) ? clothingSize : null;

        boolean useRelevance = "relevance".equalsIgnoreCase(sort) && q != null;

        if (useRelevance) {
            // FULLTEXT path (fast + ranked)
            Pageable pageable = PageRequest.of(page, size); // ORDER BY handled in native SQL
            Page<Product> p = productRepository.searchFulltext(
                    q, category, color, clothingSize, season, description, minPrice, maxPrice, pageable
            );
            return new ProductPage(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
        }


        Specification<Product> spec = Specification
                .where(ProductSpecifications.search(q))
                .and(ProductSpecifications.hasCategory(category))
                .and(ProductSpecifications.hasColor(color))
                .and(ProductSpecifications.hasProductDisplayName(description))
                .and(ProductSpecifications.isSeason(season))
                .and(ProductSpecifications.hasSize(clothingSize))
                .and(ProductSpecifications.minPrice(minPrice))
                .and(ProductSpecifications.maxPrice(maxPrice));

        Sort sortSpec = switch (sort == null ? "" : sort) {
            case "popularity" -> Sort.by(Sort.Direction.DESC, "popularityScore");
            case "price_asc"  -> Sort.by(Sort.Direction.ASC,  "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "oldest"     -> Sort.by(Sort.Direction.ASC,  "id");
            case "newest"     -> Sort.by(Sort.Direction.DESC, "id");
            // optional "relevance" mapping can remain the default when using LIKE
            default           -> Sort.by(Sort.Direction.DESC, "id");
        };

        Page<Product> p = productRepository.findAll(spec, PageRequest.of(page, size, sortSpec));

        return new ProductPage(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }


    @Transactional
    public void trackEvent(String id, String type) {
        switch (type == null ? "" : type.toLowerCase()) {
            case "view" -> productRepository.incViewsAndScore(id);
            case "click" -> productRepository.incClicksAndScore(id);
            case "purchase" -> productRepository.incPurchasesAndScore(id);
            default -> throw new IllegalArgumentException("Unknown event type: " + type);
        }
    }

    public Product findProduct(String id) {
        return productRepository.findById(id).orElseThrow();
    }
}
