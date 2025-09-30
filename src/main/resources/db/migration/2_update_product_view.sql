
UPDATE product
SET
    views           = COALESCE(views, 0),
    clicks           = COALESCE(clicks, 0),
    purchases        = COALESCE(purchases, 0),
    created_at       = COALESCE(created_at, NOW()),
    popularity_score = COALESCE(popularity_score, 0);


UPDATE product
SET popularity_score =
        COALESCE(views,0)
            + 3*COALESCE(clicks,0)
            + 10*COALESCE(purchases,0)
            + GREATEST(0, 30 - DATEDIFF(CURDATE(), COALESCE(created_at, CURDATE())));