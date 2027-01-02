INSERT INTO exercises (name, muscle_group, description, equipment, gif_url)
SELECT seed.name, seed.muscle_group, seed.description, seed.equipment, seed.gif_url
FROM (VALUES
    ('Bench Press', 'CHEST', 'Lie flat on a bench, grip the barbell slightly wider than shoulder width, lower it under control to your chest, and press back up.', 'BARBELL', '/images/exercises/bench-press.gif'),
    ('Incline Dumbbell Press', 'CHEST', 'Set the bench to a 30-45 degree incline, press dumbbells upward and slightly inward without locking out your elbows.', 'DUMBBELL', '/images/exercises/incline-dumbbell-press.gif'),
    ('Lat Pulldown', 'BACK', 'Sit at the pulldown machine, grip the bar wide, and pull it smoothly toward your upper chest while engaging your lats.', 'CABLE', '/images/exercises/lat-pulldown.gif'),
    ('Barbell Row', 'BACK', 'Hinge at the hips with a flat back and pull the barbell toward your lower chest or upper abdomen while squeezing your shoulder blades.', 'BARBELL', '/images/exercises/barbell-row.gif'),
    ('Barbell Squat', 'LEGS', 'Position the barbell across your upper back, descend at the hips and knees until thighs reach at least parallel, then drive back up.', 'BARBELL', '/images/exercises/barbell-squat.gif'),
    ('Leg Press', 'LEGS', 'Place feet shoulder-width apart on the sled, lower the weight under control, and press up without lifting your lower back off the pad.', 'MACHINE', '/images/exercises/leg-press.gif'),
    ('Overhead Press', 'SHOULDERS', 'Press a barbell or dumbbells overhead while keeping your core braced and torso steady.', 'BARBELL', '/images/exercises/overhead-press.gif'),
    ('Lateral Raise', 'SHOULDERS', 'Stand tall with dumbbells at your sides and raise your arms out to shoulder height with a slight bend in the elbows.', 'DUMBBELL', '/images/exercises/lateral-raise.gif'),
    ('Biceps Curl', 'BICEPS', 'Hold dumbbells or a barbell with a supinated grip and curl upward without swinging your torso.', 'DUMBBELL', '/images/exercises/biceps-curl.gif'),
    ('Triceps Pushdown', 'TRICEPS', 'Keep elbows tucked close to your sides and extend your forearms downward using a cable bar or rope attachment.', 'CABLE', '/images/exercises/triceps-pushdown.gif'),
    ('Wrist Curl', 'FOREARMS', 'Rest your forearms on a bench or thighs and curl your wrists upward and downward in a controlled motion.', 'DUMBBELL', '/images/exercises/wrist-curl.gif'),
    ('Plank', 'ABS', 'Hold a straight body line supported on your forearms and toes while bracing your core and glutes.', 'BODYWEIGHT', '/images/exercises/plank.gif'),
    ('Treadmill Run', 'CARDIO', 'Set speed and incline on a treadmill and maintain a steady pace aligned with your conditioning goal.', 'MACHINE', '/images/exercises/treadmill-run.gif')
) AS seed(name, muscle_group, description, equipment, gif_url)
WHERE NOT EXISTS (
    SELECT 1
    FROM exercises existing
    WHERE existing.name = seed.name
);
