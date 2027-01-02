INSERT INTO exercises (name, muscle_group, description, equipment, gif_url)
SELECT v.name, v.muscle_group, v.description, v.equipment, v.gif_url
FROM (
         VALUES
             ('Band Reverse Wrist Curl', 'FOREARMS', 'Anchor or step on a resistance band with forearms supported, then extend your wrists upward with an overhand grip and lower slowly.', 'BAND', '/images/exercises/forearms/band-reverse-wrist-curl.gif'),
             ('Band Wrist Curl', 'FOREARMS', 'Brace your forearms on a bench or thighs holding a resistance band with palms up, curl your wrists upward, and lower under control.', 'BAND', '/images/exercises/forearms/band-wrist-curl.gif'),
             ('Barbell Palms Down Wrist Curl Over A Bench', 'FOREARMS', 'Rest your forearms over a flat bench with palms facing down on a barbell, extend your wrists upward, and lower smoothly.', 'BARBELL', '/images/exercises/forearms/barbell-palms-down-wrist-curl-over-a-bench.gif'),
             ('Barbell Palms Up Wrist Curl Over A Bench', 'FOREARMS', 'Support your forearms over a bench with palms up on the barbell, curl your wrists upward to flex the forearms, and lower slowly.', 'BARBELL', '/images/exercises/forearms/barbell-palms-up-wrist-curl-over-a-bench.gif'),
             ('Barbell Reverse Wrist Curl', 'FOREARMS', 'Grip a barbell overhand with forearms braced, lift the bar by extending your wrists, and return under strict control.', 'BARBELL', '/images/exercises/forearms/barbell-reverse-wrist-curl.gif'),
             ('Barbell Revers Wrist Curl V 2', 'FOREARMS', 'Perform a controlled overhand barbell wrist curl with a brief top hold and slow eccentric descent.', 'BARBELL', '/images/exercises/forearms/barbell-revers-wrist-curl-v-2.gif'),
             ('Barbell Standing Back Wrist Curl', 'FOREARMS', 'Stand tall holding a barbell behind your glutes with palms facing back, curl the bar using your wrists, and lower slowly.', 'BARBELL', '/images/exercises/forearms/barbell-standing-back-wrist-curl.gif'),
             ('Barbell Wrist Curl', 'FOREARMS', 'Brace your forearms on a bench or knees with palms up, curl the barbell upward through wrist flexion, and lower smoothly.', 'BARBELL', '/images/exercises/forearms/barbell-wrist-curl.gif'),
             ('Barbell Wrist Curl V 2', 'FOREARMS', 'Execute a strict barbell wrist curl with full finger/wrist range and no shoulder or elbow movement.', 'BARBELL', '/images/exercises/forearms/barbell-wrist-curl-v-2.gif'),
             ('Cable Reverse Wrist Curl', 'FOREARMS', 'Use a low cable attachment with palms facing down and forearms braced, extending your wrists upward under constant tension.', 'CABLE', '/images/exercises/forearms/cable-reverse-wrist-curl.gif'),
             ('Cable Standing Back Wrist Curl', 'FOREARMS', 'Stand holding a low cable behind your back and curl your wrists upward to target the forearm flexors.', 'CABLE', '/images/exercises/forearms/cable-standing-back-wrist-curl.gif'),
             ('Cable Wrist Curl', 'FOREARMS', 'Rest your forearms on a bench facing a low cable with palms up, curl your wrists upward, and lower slowly.', 'CABLE', '/images/exercises/forearms/cable-wrist-curl.gif'),
             ('Dumbbell Finger Curls', 'FOREARMS', 'Let dumbbells roll slightly down toward your fingertips with forearms supported, then flex your fingers and wrists back up.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-finger-curls.gif'),
             ('Dumbbell Lying Pronation', 'FOREARMS', 'Lie on a bench with forearm supported and rotate a light dumbbell palm-down under strict control.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-lying-pronation.gif'),
             ('Dumbbell Lying Pronation On Floor', 'FOREARMS', 'Lie on the floor with elbow tucked and rotate a light dumbbell into pronation to strengthen forearm pronators.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-lying-pronation-on-floor.gif'),
             ('Dumbbell Lying Supination', 'FOREARMS', 'Lie on a bench with forearm supported and rotate a light dumbbell palm-up smoothly without jerking.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-lying-supination.gif'),
             ('Dumbbell Lying Supination On Floor', 'FOREARMS', 'Lie on the floor with upper arm steady and rotate a light dumbbell upward into supination.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-lying-supination-on-floor.gif'),
             ('Dumbbell One Arm Reverse Wrist Curl', 'FOREARMS', 'Support one forearm with palm down and extend your wrist upward against a light dumbbell, then lower slowly.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-one-arm-reverse-wrist-curl.gif'),
             ('Dumbbell One Arm Seated Neutral Wrist Curl', 'FOREARMS', 'Sit with one forearm braced in a neutral position and flex/extend your wrist smoothly with a dumbbell.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-one-arm-seated-neutral-wrist-curl.gif'),
             ('Dumbbell One Arm Wrist Curl', 'FOREARMS', 'Brace one forearm palm-up on a bench or thigh and curl a dumbbell upward through full wrist flexion.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-one-arm-wrist-curl.gif'),
             ('Dumbbell Over Bench One Arm Reverse Wrist Curl', 'FOREARMS', 'Drape one forearm over a bench with palm down and lift a dumbbell by extending your wrist.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-over-bench-one-arm-reverse-wrist-curl.gif'),
             ('Dumbbell Over Bench One Arm Wrist Curl', 'FOREARMS', 'Rest one forearm over a bench palm-up and curl a dumbbell upward with strict forearm isolation.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-over-bench-one-arm-wrist-curl.gif'),
             ('Dumbbell Over Bench Revers Wrist Curl', 'FOREARMS', 'Support your forearm over a bench with an overhand grip and perform controlled wrist extensions.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-over-bench-revers-wrist-curl.gif'),
             ('Dumbbell Over Bench Wrist Curl', 'FOREARMS', 'Rest your forearm over a bench palm-up and curl a dumbbell upward to peak forearm flexion.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-over-bench-wrist-curl.gif'),
             ('Dumbbell Reverse Wrist Curl', 'FOREARMS', 'Hold dumbbells with palms facing down and forearms supported, extending wrists upward and lowering slowly.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-reverse-wrist-curl.gif'),
             ('Dumbbell Seated One Arm Rotate', 'FOREARMS', 'Sit with forearm braced and alternate smooth pronation/supination rotations using a light dumbbell.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-seated-one-arm-rotate.gif'),
             ('Dumbbell Seated Palms Up Wrist Curl', 'FOREARMS', 'Sit with forearms resting on your thighs and palms up, curling dumbbells upward with your wrists.', 'DUMBBELL', '/images/exercises/forearms/dumbbell-seated-palms-up-wrist-curl.gif'),
             ('Finger Curls', 'FOREARMS', 'Hold a bar or dumbbells with forearms supported and open/close your fingers to build grip and flexor endurance.', 'BARBELL', '/images/exercises/forearms/finger-curls.gif'),
             ('Kettlebell Alternating Hang Clean', 'FOREARMS', 'Hinge and alternate snapping kettlebells from the hang into the rack position, challenging grip and forearm stability.', 'KETTLEBELL', '/images/exercises/forearms/kettlebell-alternating-hang-clean.gif'),
             ('Lever Gripper Hands', 'FOREARMS', 'Squeeze a hand gripper or lever trainer to full closure with controlled release to build crushing grip strength.', 'MACHINE', '/images/exercises/forearms/lever-gripper-hands.gif'),
             ('Modified Push Up To Lower Arms', 'FOREARMS', 'Perform a controlled push-up and transition to/from your forearms to challenge wrist, forearm, and core stability.', 'BODYWEIGHT', '/images/exercises/forearms/modified-push-up-to-lower-arms.gif'),
             ('Side Wrist Pull Stretch', 'FOREARMS', 'Extend one arm forward and gently pull the hand toward or away from your body to stretch the forearm flexors or extensors.', 'BODYWEIGHT', '/images/exercises/forearms/side-wrist-pull-stretch.gif'),
             ('Smith Seated Wrist Curl', 'FOREARMS', 'Sit with forearms supported on a bench/thighs under a Smith bar and curl your wrists upward smoothly.', 'MACHINE', '/images/exercises/forearms/smith-seated-wrist-curl.gif'),
             ('Smith Standing Back Wrist Curl', 'FOREARMS', 'Stand behind a Smith bar with palms facing back and perform controlled wrist curls without shrugging.', 'MACHINE', '/images/exercises/forearms/smith-standing-back-wrist-curl.gif'),
             ('Weighted Standing Hand Squeeze', 'FOREARMS', 'Stand tall and squeeze a weighted plate, ball, or grip trainer continuously to build isometric forearm endurance.', 'BODYWEIGHT', '/images/exercises/forearms/weighted-standing-hand-squeeze.gif'),
             ('Wrist Circles', 'FOREARMS', 'Rotate both wrists in smooth, controlled circles in both directions to warm up and mobilize the forearm joints.', 'BODYWEIGHT', '/images/exercises/forearms/wrist-circles.gif'),
             ('Wrist Rollerer', 'FOREARMS', 'Hold a wrist roller with arms extended at shoulder height and wind the weight up and down using alternating wrist turns.', 'BODYWEIGHT', '/images/exercises/forearms/wrist-rollerer.gif')
     ) AS v(name, muscle_group, description, equipment, gif_url)
WHERE NOT EXISTS (
    SELECT 1
    FROM exercises e
    WHERE LOWER(e.name) = LOWER(v.name)
       OR e.gif_url = v.gif_url
);
