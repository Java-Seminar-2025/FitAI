INSERT INTO exercises (name, muscle_group, description, equipment, gif_url)
SELECT v.name, v.muscle_group, v.description, v.equipment, v.gif_url
FROM (
         VALUES
             ('Astride Jumps Male', 'CARDIO', 'Perform rhythmic straddle/jack-style jumps with soft knees and steady breathing to raise heart rate.', 'BODYWEIGHT', '/images/exercises/cardio/astride-jumps-male.gif'),
             ('Back And Forth Step', 'CARDIO', 'Step quickly forward and back across a line or cone with light footwork and braced core.', 'BODYWEIGHT', '/images/exercises/cardio/back-and-forth-step.gif'),
             ('Bear Crawl', 'CARDIO', 'Move forward on hands and toes with knees hovering low off the floor, coordinating opposite hand and foot.', 'BODYWEIGHT', '/images/exercises/cardio/bear-crawl.gif'),
             ('Burpee', 'CARDIO', 'Drop into a plank, perform a chest-to-floor or controlled push-up, snap feet forward, and jump up smoothly.', 'BODYWEIGHT', '/images/exercises/cardio/burpee.gif'),
             ('Cycle Cross Trainer', 'CARDIO', 'Maintain an upright posture on the elliptical/cross trainer and drive pedals at a steady cadence.', 'MACHINE', '/images/exercises/cardio/cycle-cross-trainer.gif'),
             ('Dumbbell Burpee', 'CARDIO', 'Perform a burpee holding light dumbbells at your sides or shoulders, keeping wrists neutral and landings soft.', 'DUMBBELL', '/images/exercises/cardio/dumbbell-burpee.gif'),
             ('Half Knee Bends Male', 'CARDIO', 'Execute rhythmic half-squat bends with controlled knee tracking to warm up legs and elevate conditioning.', 'BODYWEIGHT', '/images/exercises/cardio/half-knee-bends-male.gif'),
             ('High Knee Against Wall', 'CARDIO', 'Brace hands against a wall at a slight lean and drive knees rapidly up toward chest height.', 'BODYWEIGHT', '/images/exercises/cardio/high-knee-against-wall.gif'),
             ('Jack Burpee', 'CARDIO', 'Combine a jumping-jack foot movement with a burpee transition for high-output conditioning.', 'BODYWEIGHT', '/images/exercises/cardio/jack-burpee.gif'),
             ('Jack Jump Male', 'CARDIO', 'Perform continuous, light-footed jumping jacks with full arm arcs and relaxed shoulders.', 'BODYWEIGHT', '/images/exercises/cardio/jack-jump-male.gif'),
             ('Jump Rope', 'CARDIO', 'Turn the rope using small wrist rotations and bounce lightly on the balls of your feet.', 'BODYWEIGHT', '/images/exercises/cardio/jump-rope.gif'),
             ('Mountain Climber', 'CARDIO', 'From a high plank, alternate driving knees rapidly toward your chest while keeping hips level.', 'BODYWEIGHT', '/images/exercises/cardio/mountain-climber.gif'),
             ('Push To Run', 'CARDIO', 'Transition explosively from a push-up/floor position into a fast running drive or sprint drill.', 'BODYWEIGHT', '/images/exercises/cardio/push-to-run.gif'),
             ('Run', 'CARDIO', 'Maintain an upright posture, midfoot strike, and relaxed arm swing at a steady aerobic or interval pace.', 'BODYWEIGHT', '/images/exercises/cardio/run.gif'),
             ('Run Equipment', 'CARDIO', 'Perform a treadmill or track running session with controlled cadence and incline/speed adjustments.', 'MACHINE', '/images/exercises/cardio/run-equipment.gif'),
             ('Scissor Jumps Male', 'CARDIO', 'From a staggered lunge stance, jump and switch legs midair into the opposite stance with soft landings.', 'BODYWEIGHT', '/images/exercises/cardio/scissor-jumps-male.gif'),
             ('Semi Squat Jump Male', 'CARDIO', 'Dip into a partial squat and jump upward with quick rebound and knee alignment.', 'BODYWEIGHT', '/images/exercises/cardio/semi-squat-jump-male.gif'),
             ('Short Stride Run', 'CARDIO', 'Run with quick, compact steps under your center of mass to emphasize turnover and agility.', 'BODYWEIGHT', '/images/exercises/cardio/short-stride-run.gif'),
             ('Skater Hops', 'CARDIO', 'Bound laterally from one foot to the other, absorbing each landing softly with hip and glute stability.', 'BODYWEIGHT', '/images/exercises/cardio/skater-hops.gif'),
             ('Ski Step', 'CARDIO', 'Hop or step rhythmically side-to-side like cross-country skiing with coordinated arm swings.', 'BODYWEIGHT', '/images/exercises/cardio/ski-step.gif'),
             ('Star Jump Male', 'CARDIO', 'Explode upward from a crouch extending arms and legs outward into a star shape, then land softly.', 'BODYWEIGHT', '/images/exercises/cardio/star-jump-male.gif'),
             ('Stationary Bike Run V 3', 'CARDIO', 'Cycle at a high cadence with moderate resistance on a stationary bike while keeping shoulders relaxed.', 'MACHINE', '/images/exercises/cardio/stationary-bike-run-v-3.gif'),
             ('Stationary Bike Walk', 'CARDIO', 'Pedal at a steady, low-to-moderate tempo on a stationary bike for warm-up or active recovery.', 'MACHINE', '/images/exercises/cardio/stationary-bike-walk.gif'),
             ('Swing 360', 'CARDIO', 'Perform a controlled rotational swing/conditioning drill with braced core and safe pivot mechanics.', 'BODYWEIGHT', '/images/exercises/cardio/swing-360.gif'),
             ('Walk Elliptical Cross Trainer', 'CARDIO', 'Move smoothly through a low-impact elliptical stride with tall posture and engaged core.', 'MACHINE', '/images/exercises/cardio/walk-elliptical-cross-trainer.gif'),
             ('Walking High Knees Lunge', 'CARDIO', 'Step into a lunge and drive the rear knee high as you transition forward for mobility and cardio.', 'BODYWEIGHT', '/images/exercises/cardio/walking-high-knees-lunge.gif'),
             ('Walking On Incline Treadmill', 'CARDIO', 'Walk at a steady pace on an inclined treadmill without leaning heavily on the handrails.', 'MACHINE', '/images/exercises/cardio/walking-on-incline-treadmill.gif'),
             ('Walking On Stepmill', 'CARDIO', 'Climb the rotating steps at a controlled rhythm, keeping hips extended and posture upright.', 'MACHINE', '/images/exercises/cardio/walking-on-stepmill.gif'),
             ('Wheel Run', 'CARDIO', 'Use a manual/curved treadmill or conditioning wheel to drive steady sprints with strong core control.', 'MACHINE', '/images/exercises/cardio/wheel-run.gif')
     ) AS v(name, muscle_group, description, equipment, gif_url)
WHERE NOT EXISTS (
    SELECT 1
    FROM exercises e
    WHERE LOWER(e.name) = LOWER(v.name)
       OR e.gif_url = v.gif_url
);
