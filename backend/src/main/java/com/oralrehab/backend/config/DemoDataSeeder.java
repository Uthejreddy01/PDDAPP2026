package com.oralrehab.backend.config;

import com.oralrehab.backend.model.DailyLog;
import com.oralrehab.backend.model.Exercise;
import com.oralrehab.backend.model.ExerciseLog;
import com.oralrehab.backend.model.Message;
import com.oralrehab.backend.model.User;
import com.oralrehab.backend.repository.DailyLogRepository;
import com.oralrehab.backend.repository.ExerciseRepository;
import com.oralrehab.backend.repository.MessageRepository;
import com.oralrehab.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class DemoDataSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DailyLogRepository dailyLogRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            seedDemoData();
        }
    }

    public String seedDemoData() {
        // 0. Base Master Exercises
        Exercise exJaw = findOrCreateExercise("Jaw Stretch", "Active range of motion jaw stretch");
        Exercise exMouth = findOrCreateExercise("Mouth Opening", "Vertical mouth opening stretch using tongue depressors");
        Exercise exTongue = findOrCreateExercise("Tongue Press", "Palatal tongue press isometric exercise");
        List<Exercise> defaultExercises = List.of(exJaw, exMouth, exTongue);

        // 1. Create Doctor Rahul (rahul@simats.com)
        User doctorRahul = userRepository.findByEmail("rahul@simats.com").orElseGet(() -> {
            User doc = new User();
            doc.setEmail("rahul@simats.com");
            return doc;
        });
        doctorRahul.setName("Dr. Rahul");
        doctorRahul.setPassword(passwordEncoder.encode("password123"));
        doctorRahul.setRole("doctor");
        doctorRahul = userRepository.save(doctorRahul);

        // Alias Doctor Gautam (gautam@simats.com / doctor@simats.com)
        User doctorGautam = userRepository.findByEmail("gautam@simats.com").orElseGet(() -> {
            User doc = new User();
            doc.setEmail("gautam@simats.com");
            return doc;
        });
        doctorGautam.setName("Dr. Gautam");
        doctorGautam.setPassword(passwordEncoder.encode("password123"));
        doctorGautam.setRole("doctor");
        doctorGautam = userRepository.save(doctorGautam);

        userRepository.findByEmail("doctor@simats.com").ifPresent(d -> {
            d.setName("Dr. Gautam");
            d.setPassword(passwordEncoder.encode("password123"));
            d.setRole("doctor");
            userRepository.save(d);
        });

        final UUID rahulId = doctorRahul.getId();

        // 2. Patient Definitions: 5 Patients with 2-day staggered surgery dates & different pain profiles
        class PatientSpec {
            String name;
            String email;
            String condition;
            int daysAgo;
            int[] pains;
            int[] roms;
            String doctorMsg;
            String patientReply;

            PatientSpec(String name, String email, String condition, int daysAgo, int[] pains, int[] roms, String doctorMsg, String patientReply) {
                this.name = name;
                this.email = email;
                this.condition = condition;
                this.daysAgo = daysAgo;
                this.pains = pains;
                this.roms = roms;
                this.doctorMsg = doctorMsg;
                this.patientReply = patientReply;
            }
        }

        List<PatientSpec> specs = List.of(
            // Patient 1: Sai - OSMF (Severe Pain, 10 days)
            new PatientSpec(
                "Sai", "sai@simats.com", "Oral Submucous Fibrosis (OSMF)", 10,
                new int[]{9, 9, 8, 9, 8, 8, 7, 8, 8, 7},
                new int[]{12, 13, 14, 15, 15, 16, 17, 17, 18, 18},
                "Hello Sai, I noticed your pain score remains high (7-8/10). I have adjusted your hold duration to 2s. Apply warm compresses before stretching.",
                "Thank you Dr. Rahul, the reduced hold time helps with the jaw strain."
            ),
            // Patient 2: Lucky - TMJ Ankylosis (Severe Pain, 8 days)
            new PatientSpec(
                "Lucky", "lucky@simats.com", "TMJ Ankylosis Surgery", 8,
                new int[]{8, 8, 7, 8, 7, 7, 6, 7},
                new int[]{14, 15, 16, 17, 18, 19, 20, 21},
                "Hi Lucky, keep your stretch intensity gentle. Do not force beyond 20mm until joint inflammation reduces.",
                "Understood Dr. Rahul, performing gentle 15mm holds now."
            ),
            // Patient 3: Rex - Mandibular Reconstruction (Normal Pain, 6 days)
            new PatientSpec(
                "Rex", "rex@simats.com", "Mandibular Reconstruction", 6,
                new int[]{5, 5, 4, 3, 3, 2},
                new int[]{20, 23, 26, 29, 32, 35},
                "Great progress Rex! Your mouth opening reached 35mm with pain down to 2. Keep up the daily routine.",
                "Thank you Dr. Rahul! The jaw movement feels very smooth today."
            ),
            // Patient 4: Roy - Post-Radiation Trismus (Normal Pain, 4 days)
            new PatientSpec(
                "Roy", "roy@simats.com", "Post-Radiation Trismus", 4,
                new int[]{4, 3, 3, 2},
                new int[]{22, 26, 30, 34},
                "Excellent steady recovery Roy. Your pain dropped to 2/10 and mobility is improving rapidly.",
                "Exercises feel comfortable today, Dr. Rahul. Feeling much better!"
            ),
            // Patient 5: Rai - Orthognathic Surgery (Normal Pain, 2 days)
            new PatientSpec(
                "Rai", "rai@simats.com", "Orthognathic Surgery", 2,
                new int[]{3, 2},
                new int[]{24, 28},
                "Good post-op start Rai. Your mouth opening of 28mm is right on target for Day 2.",
                "Slight soreness post-op, but overall managing well. Thanks Dr. Rahul."
            )
        );

        LocalDate today = LocalDate.now();

        for (PatientSpec spec : specs) {
            // Save or update Patient
            User p = userRepository.findByEmail(spec.email).orElseGet(() -> {
                User u = new User();
                u.setEmail(spec.email);
                return u;
            });

            LocalDate surgeryDate = today.minusDays(spec.daysAgo);
            p.setName(spec.name);
            p.setPassword(passwordEncoder.encode("password123"));
            p.setRole("patient");
            p.setDoctorId(rahulId);
            p.setSurgeryDate(surgeryDate.toString());
            p.setCondition(spec.condition);
            p.setRecoveryDay(spec.daysAgo);
            p.setIsOnboarded(true);
            p.setAlgorithmMode("dynamic");
            p.setAssignedReps(12);
            p.setAssignedSets(2);
            p.setAssignedHoldSec(4);

            User savedPatient = userRepository.save(p);

            // Clean previous logs for clean test run
            List<DailyLog> oldLogs = dailyLogRepository.findByUserId(savedPatient.getId());
            if (oldLogs != null && !oldLogs.isEmpty()) {
                dailyLogRepository.deleteAll(oldLogs);
            }

            // Seed Daily Logs for each day from surgery until today
            for (int i = 0; i < spec.pains.length; i++) {
                LocalDate logDate = surgeryDate.plusDays(i);
                DailyLog log = new DailyLog();
                log.setUser(savedPatient);
                log.setDate(logDate.toString());
                log.setPainLevel(spec.pains[i]);
                log.setRomMm(spec.roms[i]);
                log.setFeedback("Day " + (i + 1) + " post-op (" + spec.condition + "): Pain " + spec.pains[i] + "/10, ROM " + spec.roms[i] + "mm");
                log.setReportedBy("self");
                log.setAlgorithmMode("dynamic");
                log.setAssignedReps(10 + i);
                log.setAssignedSets(2);
                log.setAssignedHoldSec(3);
                log.setOverallStatus("completed");

                List<ExerciseLog> exercises = new ArrayList<>();
                for (Exercise masterEx : defaultExercises) {
                    ExerciseLog ex = new ExerciseLog();
                    ex.setDailyLog(log);
                    ex.setExercise(masterEx);
                    ex.setName(masterEx.getName());
                    ex.setCompleted(true);
                    exercises.add(ex);
                }
                log.setExercises(exercises);
                dailyLogRepository.save(log);
            }

            // Seed Conversation Messages
            List<Message> oldMsgs = messageRepository.findConversation(savedPatient.getId(), rahulId);
            if (oldMsgs == null || oldMsgs.isEmpty()) {
                Message m1 = new Message();
                m1.setSenderId(rahulId);
                m1.setReceiverId(savedPatient.getId());
                m1.setContent(spec.doctorMsg);
                m1.setTimestamp(LocalDateTime.now().minusHours(4));
                m1.setRead(true);
                messageRepository.save(m1);

                Message m2 = new Message();
                m2.setSenderId(savedPatient.getId());
                m2.setReceiverId(rahulId);
                m2.setContent(spec.patientReply);
                m2.setTimestamp(LocalDateTime.now().minusHours(2));
                m2.setRead(true);
                messageRepository.save(m2);
            }
        }

        // Also seed default patient@simats.com linked to Dr. Rahul
        userRepository.findByEmail("patient@simats.com").ifPresent(p -> {
            p.setPassword(passwordEncoder.encode("password123"));
            p.setDoctorId(rahulId);
            userRepository.save(p);
        });

        return "Successfully Seeded Doctor Dr. Rahul (rahul@simats.com) and 5 Patients (Sai, Lucky, Rex, Roy, Rai) with Staggered Surgeries, Daily Logs & Clinical Messages!";
    }

    private Exercise findOrCreateExercise(String name, String description) {
        return exerciseRepository.findAll().stream()
                .filter(ex -> name.equalsIgnoreCase(ex.getName()))
                .findFirst()
                .orElseGet(() -> {
                    Exercise ex = new Exercise();
                    ex.setName(name);
                    ex.setDescription(description);
                    ex.setCategory("Range of Motion");
                    return exerciseRepository.save(ex);
                });
    }
}
