package com.oralrehab.backend.service;

import com.oralrehab.backend.dto.IntensityResponse;
import com.oralrehab.backend.model.DailyLog;
import com.oralrehab.backend.model.User;
import com.oralrehab.backend.repository.DailyLogRepository;
import com.oralrehab.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdaptiveAlgorithmService {

    @Autowired
    private DailyLogRepository dailyLogRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Evaluates the submitted daily log, computes the next day's intensity using either
     * the static (day-based) or dynamic (pain + adherence + trend) algorithm,
     * persists the result back to the log entity, and increments the user's recovery day.
     *
     * @return IntensityResponse containing level, reps, holdSec, sets for the next session
     */
    public IntensityResponse adaptRoutine(DailyLog savedLog, boolean isNewLog) {
        if (savedLog == null) {
            return new IntensityResponse("static", 4, 3, 1, "static");
        }
        User user = savedLog.getUser();
        String userMode = (user != null && user.getAlgorithmMode() != null) ? user.getAlgorithmMode() : "static";
        String mode = savedLog.getAlgorithmMode() != null ? savedLog.getAlgorithmMode() : userMode;

        IntensityResponse next;

        if ("dynamic".equalsIgnoreCase(mode)) {
            next = computeDynamic(savedLog, user);
        } else {
            int recoveryDay = (user != null && user.getRecoveryDay() != null) ? user.getRecoveryDay() : 0;
            next = computeStatic(recoveryDay);
        }

        // Persist next intensity back onto the saved log
        savedLog.setAssignedIntensityLevel(next.getLevel());
        savedLog.setAssignedReps(next.getReps());
        savedLog.setAssignedHoldSec(next.getHoldSec());
        savedLog.setAssignedSets(next.getSets());
        dailyLogRepository.save(savedLog);

        if (isNewLog && user != null) {
            // Increment recovery day counter on the user
            int currentDay = user.getRecoveryDay() != null ? user.getRecoveryDay() : 0;
            user.setRecoveryDay(currentDay + 1);
            userRepository.save(user);
        }

        return next;
    }

    // ─── Static Algorithm (day-based progression) ────────────────────────────

    private IntensityResponse computeStatic(int recoveryDay) {
        // static: 5 exercises fixed 4 reps each
        return new IntensityResponse("static", 4, 3, 1, "static");
    }

    // ─── Dynamic Algorithm (pain + adherence + trend) ────────────────────────

    private IntensityResponse computeDynamic(DailyLog currentLog, User user) {
        int pain = currentLog.getPainLevel() != null ? currentLog.getPainLevel() : 0;
        int recoveryDay = user.getRecoveryDay() != null ? user.getRecoveryDay() : 1;

        // Base reps scale as days increase due to pain at first few days
        int baseReps;
        if (recoveryDay <= 3) baseReps = 4;
        else if (recoveryDay <= 7) baseReps = 8;
        else if (recoveryDay <= 14) baseReps = 12;
        else if (recoveryDay <= 21) baseReps = 16;
        else baseReps = 20;

        // Dynamic adjustment based on pain
        int reps = baseReps;
        if (pain > 7) {
            reps = Math.max(4, reps - 3);
        } else if (pain <= 3) {
            reps = Math.min(25, reps + 2);
        }

        // Sets progression
        int sets = 1;
        if (recoveryDay > 14) sets = 3;
        else if (recoveryDay > 7) sets = 2;

        // Hold duration progression
        int holdSec = 2;
        if (recoveryDay > 21) holdSec = 10;
        else if (recoveryDay > 14) holdSec = 7;
        else if (recoveryDay > 7) holdSec = 5;
        else if (recoveryDay > 3) holdSec = 3;

        String level = "easy";
        if (reps >= 15) level = "hard";
        else if (reps >= 10) level = "medium";

        return new IntensityResponse(level, reps, holdSec, sets, "dynamic");
    }

    /**
     * Look at the last 3 pain logs to determine trend: improving / stable / worsening
     */
    private String computeTrend(User user) {
        List<DailyLog> recentLogs = dailyLogRepository.findTop3ByUserOrderByDateDesc(user);
        if (recentLogs == null || recentLogs.size() < 2) return "stable";

        int first = recentLogs.get(0).getPainLevel() != null ? recentLogs.get(0).getPainLevel() : 5;
        int last  = recentLogs.get(recentLogs.size() - 1).getPainLevel() != null
                ? recentLogs.get(recentLogs.size() - 1).getPainLevel() : 5;

        if (last > first + 1) return "worsening";
        if (last < first - 1) return "improving";
        return "stable";
    }
}
