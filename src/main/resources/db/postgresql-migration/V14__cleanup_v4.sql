DELETE FROM exercises
WHERE LOWER(TRIM(name)) IN (
                            'bench press',
                            'incline dumbbell press',
                            'barbell row',
                            'leg press',
                            'overhead press',
                            'lateral raises',
                            'plank',
                            'lat pulldown',
                            'biceps curl',
                            'triceps pushdown',
                            'wrist curl',
                            'treadmill run'
    )
  AND (
    gif_url IS NULL
        OR gif_url NOT LIKE '/images/exercises/%/%'
    );
