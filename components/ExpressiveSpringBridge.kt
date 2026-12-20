// Canonical: feed a plain-object spring simulation from Material's expressive MotionScheme.
//
// When a custom component owns its own per-frame physics (a docked sheet drag, a card stack,
// a flight), it cannot take a Compose FiniteAnimationSpec — but it can take the same numbers.
// Convert the scheme's SpringSpecs to (duration, bounce) once and drive the existing solver:
//
//   val openSpring   = MotionSpring.fromComposeSpring(scheme.slowSpatialSpec<Float>())    // large/expanding
//   val closeSpring  = MotionSpring.fromComposeSpring(scheme.defaultSpatialSpec<Float>()) // fold-back that must LAND on a rect
//   val detentSpring = MotionSpring.fromComposeSpring(scheme.defaultSpatialSpec<Float>()) // rests, keyboard rides, drag release
//
// Lesson (OnePicker): the fast tier (ζ 0.6) on a fold/keyboard ride overshoots its target rect
// and steps 33–44 pt in one 120 Hz frame — a visible jump the settling tests caught. Anything
// that must land exactly (a rect, the IME edge) takes default-spatial; reserve fast-spatial
// for free-flight exits with no landing constraint.
//
// Tier values (material3 1.5 expressive): slow = damping 0.8 / stiffness 200 (~0.44 s, bounce 0.2),
// default = 0.8 / 380 (~0.32 s, bounce 0.2), fast = 0.6 / 800 (~0.22 s, bounce 0.4).
// duration = 2π/√stiffness, bounce = 1 − dampingRatio.
//
// Reduce Motion: the scheme's specs become tweens; fromComposeSpring falls back to the reduced
// fade duration, and the simulation's own reduced path (fade instead of travel) does the rest.
//
// Core bridge (ai.opencode.core.motion.MotionSpring companion):
//
//   fun fromComposeSpring(spec: FiniteAnimationSpec<*>): MotionSpring {
//       val spring = spec as? SpringSpec<*> ?: return MotionSpring(reducedDuration, 0.0)
//       val omega = sqrt(spring.stiffness.toDouble())
//       return MotionSpring(
//           duration = 2 * PI / max(omega, 0.01),
//           bounce = (1 - spring.dampingRatio.toDouble()).coerceIn(-0.99, 0.99),
//       )
//   }
//
// Wiring (OnePickerController): constructor-injected MotionScheme (default the app's
// OpenCodeMotionScheme()), springs derived once as properties, every simulation call site
// reads duration/bounce off them. No simulation API change, so its tests keep pinning
// positions/settling rather than spring constants.
