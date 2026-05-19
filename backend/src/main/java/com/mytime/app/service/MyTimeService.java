package com.mytime.app.service;

import com.mytime.app.dto.MealEntryRequest;
import com.mytime.app.dto.MealEntryResponse;
import com.mytime.app.dto.OverviewResponse;
import com.mytime.app.dto.ProfileRequest;
import com.mytime.app.dto.ProfileResponse;
import com.mytime.app.dto.ProgressEntryRequest;
import com.mytime.app.dto.ProgressEntryResponse;
import com.mytime.app.dto.TimeBlockRequest;
import com.mytime.app.dto.TimeBlockResponse;
import com.mytime.app.model.BlockCategory;
import com.mytime.app.model.MealEntry;
import com.mytime.app.model.ProgressEntry;
import com.mytime.app.model.ProgressMetricType;
import com.mytime.app.model.TimeBlock;
import com.mytime.app.model.UserProfile;
import com.mytime.app.repository.MealEntryRepository;
import com.mytime.app.repository.ProgressEntryRepository;
import com.mytime.app.repository.TimeBlockRepository;
import com.mytime.app.repository.UserProfileRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MyTimeService {

    private final UserProfileRepository userProfileRepository;
    private final TimeBlockRepository timeBlockRepository;
    private final MealEntryRepository mealEntryRepository;
    private final ProgressEntryRepository progressEntryRepository;

    public MyTimeService(
            UserProfileRepository userProfileRepository,
            TimeBlockRepository timeBlockRepository,
            MealEntryRepository mealEntryRepository,
            ProgressEntryRepository progressEntryRepository
    ) {
        this.userProfileRepository = userProfileRepository;
        this.timeBlockRepository = timeBlockRepository;
        this.mealEntryRepository = mealEntryRepository;
        this.progressEntryRepository = progressEntryRepository;
    }

    @Transactional(readOnly = true)
    public OverviewResponse getOverview() {
        UserProfile profile = getProfileEntity();
        List<TimeBlock> blocks = timeBlockRepository.findAllByOrderByDayOfWeekAscStartTimeAsc();
        List<MealEntry> meals = mealEntryRepository.findAllByOrderByEatenAtDesc();
        List<ProgressEntry> progressEntries = progressEntryRepository.findAllByOrderByRecordedAtDesc();

        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay().minusNanos(1);
        List<MealEntry> todaysMeals = mealEntryRepository.findByEatenAtBetweenOrderByEatenAtDesc(startOfDay, endOfDay);

        int consumedCalories = todaysMeals.stream().mapToInt(MealEntry::getCalories).sum();
        int consumedProtein = todaysMeals.stream().mapToInt(MealEntry::getProteinGrams).sum();
        long studyMinutes = sumMinutesByCategory(blocks, BlockCategory.CLASS) + sumMinutesByCategory(blocks, BlockCategory.STUDY);
        long workoutMinutes = sumMinutesByCategory(blocks, BlockCategory.GYM);
        long gymSessions = blocks.stream().filter(block -> block.getCategory() == BlockCategory.GYM).count();
        BigDecimal latestWeight = progressEntries.stream()
                .filter(entry -> entry.getMetricType() == ProgressMetricType.WEIGHT)
                .map(ProgressEntry::getValue)
                .findFirst()
                .orElse(BigDecimal.ZERO);

        List<OverviewResponse.SummaryCard> cards = List.of(
                new OverviewResponse.SummaryCard("Hora de despertar", profile.getWakeUpTime().toString(), "objetivo diario"),
                new OverviewResponse.SummaryCard("Clases + estudio", formatHours(studyMinutes), "plan semanal"),
                new OverviewResponse.SummaryCard("Sesiones de gym", String.valueOf(gymSessions), "meta " + profile.getWeeklyWorkoutGoal()),
                new OverviewResponse.SummaryCard("Peso actual", latestWeight.compareTo(BigDecimal.ZERO) > 0 ? latestWeight + " kg" : "Sin dato", "ultimo registro")
        );

        return new OverviewResponse(
                mapProfile(profile),
                cards,
                new OverviewResponse.TodaySummary(
                        consumedCalories,
                        profile.getDailyCalorieTarget(),
                        consumedProtein,
                        profile.getDailyProteinTarget(),
                        studyMinutes,
                        workoutMinutes
                ),
                blocks.stream().sorted(Comparator.comparing(TimeBlock::getDayOfWeek).thenComparing(TimeBlock::getStartTime)).limit(6).map(this::mapTimeBlock).toList(),
                meals.stream().limit(5).map(this::mapMeal).toList(),
                progressEntries.stream().limit(5).map(this::mapProgress).toList(),
                buildSuggestions(profile, consumedCalories, consumedProtein, gymSessions, studyMinutes)
        );
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile() {
        return mapProfile(getProfileEntity());
    }

    public ProfileResponse updateProfile(ProfileRequest request) {
        UserProfile profile = getProfileEntity();
        profile.setFullName(request.fullName());
        profile.setWakeUpTime(request.wakeUpTime());
        profile.setSleepTime(request.sleepTime());
        profile.setDailyCalorieTarget(request.dailyCalorieTarget());
        profile.setDailyProteinTarget(request.dailyProteinTarget());
        profile.setWeeklyWorkoutGoal(request.weeklyWorkoutGoal());
        profile.setWeeklyStudyGoalHours(request.weeklyStudyGoalHours());
        return mapProfile(userProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TimeBlockResponse> getTimeBlocks() {
        return timeBlockRepository.findAllByOrderByDayOfWeekAscStartTimeAsc().stream().map(this::mapTimeBlock).toList();
    }

    public TimeBlockResponse createTimeBlock(TimeBlockRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new IllegalArgumentException("La hora de termino debe ser mayor a la hora de inicio.");
        }

        TimeBlock block = new TimeBlock();
        block.setTitle(request.title());
        block.setCategory(request.category());
        block.setDayOfWeek(request.dayOfWeek());
        block.setStartTime(request.startTime());
        block.setEndTime(request.endTime());
        block.setLocation(request.location());
        block.setNotes(request.notes());
        return mapTimeBlock(timeBlockRepository.save(block));
    }

    public TimeBlockResponse updateTimeBlock(Long id, TimeBlockRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new IllegalArgumentException("La hora de termino debe ser mayor a la hora de inicio.");
        }

        TimeBlock block = timeBlockRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe el bloque solicitado."));

        block.setTitle(request.title());
        block.setCategory(request.category());
        block.setDayOfWeek(request.dayOfWeek());
        block.setStartTime(request.startTime());
        block.setEndTime(request.endTime());
        block.setLocation(request.location());
        block.setNotes(request.notes());
        return mapTimeBlock(timeBlockRepository.save(block));
    }

    public void deleteTimeBlock(Long id) {
        if (!timeBlockRepository.existsById(id)) {
            throw new EntityNotFoundException("No existe el bloque solicitado.");
        }
        timeBlockRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<MealEntryResponse> getMeals() {
        return mealEntryRepository.findAllByOrderByEatenAtDesc().stream().map(this::mapMeal).toList();
    }

    public MealEntryResponse createMeal(MealEntryRequest request) {
        MealEntry meal = new MealEntry();
        meal.setFoodName(request.foodName());
        meal.setMealType(request.mealType());
        meal.setCalories(request.calories());
        meal.setProteinGrams(request.proteinGrams());
        meal.setCarbsGrams(request.carbsGrams());
        meal.setFatGrams(request.fatGrams());
        meal.setEatenAt(request.eatenAt());
        meal.setNotes(request.notes());
        return mapMeal(mealEntryRepository.save(meal));
    }

    public MealEntryResponse updateMeal(Long id, MealEntryRequest request) {
        MealEntry meal = mealEntryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe la comida solicitada."));

        meal.setFoodName(request.foodName());
        meal.setMealType(request.mealType());
        meal.setCalories(request.calories());
        meal.setProteinGrams(request.proteinGrams());
        meal.setCarbsGrams(request.carbsGrams());
        meal.setFatGrams(request.fatGrams());
        meal.setEatenAt(request.eatenAt());
        meal.setNotes(request.notes());
        return mapMeal(mealEntryRepository.save(meal));
    }

    public void deleteMeal(Long id) {
        if (!mealEntryRepository.existsById(id)) {
            throw new EntityNotFoundException("No existe la comida solicitada.");
        }
        mealEntryRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ProgressEntryResponse> getProgressEntries() {
        return progressEntryRepository.findAllByOrderByRecordedAtDesc().stream().map(this::mapProgress).toList();
    }

    public ProgressEntryResponse createProgressEntry(ProgressEntryRequest request) {
        ProgressEntry entry = new ProgressEntry();
        entry.setMetricType(request.metricType());
        entry.setValue(request.value().setScale(2, RoundingMode.HALF_UP));
        entry.setUnit(request.unit());
        entry.setRecordedAt(request.recordedAt());
        entry.setNotes(request.notes());
        return mapProgress(progressEntryRepository.save(entry));
    }

    public ProgressEntryResponse updateProgressEntry(Long id, ProgressEntryRequest request) {
        ProgressEntry entry = progressEntryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe el registro de progreso solicitado."));

        entry.setMetricType(request.metricType());
        entry.setValue(request.value().setScale(2, RoundingMode.HALF_UP));
        entry.setUnit(request.unit());
        entry.setRecordedAt(request.recordedAt());
        entry.setNotes(request.notes());
        return mapProgress(progressEntryRepository.save(entry));
    }

    public void deleteProgressEntry(Long id) {
        if (!progressEntryRepository.existsById(id)) {
            throw new EntityNotFoundException("No existe el registro de progreso solicitado.");
        }
        progressEntryRepository.deleteById(id);
    }

    public void seedData() {
        if (userProfileRepository.count() > 0) {
            return;
        }

        UserProfile profile = new UserProfile();
        profile.setFullName("Diego");
        profile.setWakeUpTime(java.time.LocalTime.of(6, 30));
        profile.setSleepTime(java.time.LocalTime.of(23, 15));
        profile.setDailyCalorieTarget(2400);
        profile.setDailyProteinTarget(170);
        profile.setWeeklyWorkoutGoal(4);
        profile.setWeeklyStudyGoalHours(18);
        userProfileRepository.save(profile);

        timeBlockRepository.saveAll(List.of(
                buildBlock("Despertar y orden", BlockCategory.WAKE_UP, DayOfWeek.MONDAY, 6, 30, 7, 0, "Casa", "Agua, cama y plan del dia"),
                buildBlock("Clases de universidad", BlockCategory.CLASS, DayOfWeek.MONDAY, 8, 30, 12, 30, "Campus", "Bloque principal"),
                buildBlock("Gym fuerza", BlockCategory.GYM, DayOfWeek.MONDAY, 18, 0, 19, 15, "Gym", "Pierna y core"),
                buildBlock("Estudio guiado", BlockCategory.STUDY, DayOfWeek.TUESDAY, 16, 0, 18, 0, "Biblioteca", "Repaso de contenidos"),
                buildBlock("Clases de universidad", BlockCategory.CLASS, DayOfWeek.WEDNESDAY, 9, 0, 13, 0, "Campus", "Laboratorio"),
                buildBlock("Gym torso", BlockCategory.GYM, DayOfWeek.THURSDAY, 19, 0, 20, 15, "Gym", "Espalda y pecho"),
                buildBlock("Deep work proyecto", BlockCategory.DEEP_WORK, DayOfWeek.FRIDAY, 15, 0, 17, 0, "Home office", "Trabajo concentrado"),
                buildBlock("Preparar semana", BlockCategory.REST, DayOfWeek.SUNDAY, 20, 0, 21, 0, "Casa", "Revision general")
        ));

        mealEntryRepository.saveAll(List.of(
                buildMeal("Avena con yogur y platano", com.mytime.app.model.MealType.BREAKFAST, 520, 28, 74, 12, LocalDateTime.now().minusHours(8), "Buen arranque antes de clases"),
                buildMeal("Pollo con arroz y ensalada", com.mytime.app.model.MealType.LUNCH, 740, 55, 78, 20, LocalDateTime.now().minusHours(4), "Almuerzo principal"),
                buildMeal("Batido post entrenamiento", com.mytime.app.model.MealType.POST_WORKOUT, 310, 32, 24, 6, LocalDateTime.now().minusHours(1), "Recuperacion")
        ));

        progressEntryRepository.saveAll(List.of(
                buildProgress(ProgressMetricType.WEIGHT, new BigDecimal("78.40"), "kg", LocalDateTime.now().minusDays(2), "Peso semanal"),
                buildProgress(ProgressMetricType.SLEEP_HOURS, new BigDecimal("7.50"), "horas", LocalDateTime.now().minusDays(1), "Dormiste mejor"),
                buildProgress(ProgressMetricType.WORKOUT_MINUTES, new BigDecimal("75"), "min", LocalDateTime.now().minusHours(3), "Sesion completa")
        ));
    }

    private TimeBlock buildBlock(
            String title,
            BlockCategory category,
            DayOfWeek dayOfWeek,
            int startHour,
            int startMinute,
            int endHour,
            int endMinute,
            String location,
            String notes
    ) {
        TimeBlock block = new TimeBlock();
        block.setTitle(title);
        block.setCategory(category);
        block.setDayOfWeek(dayOfWeek);
        block.setStartTime(java.time.LocalTime.of(startHour, startMinute));
        block.setEndTime(java.time.LocalTime.of(endHour, endMinute));
        block.setLocation(location);
        block.setNotes(notes);
        return block;
    }

    private MealEntry buildMeal(
            String foodName,
            com.mytime.app.model.MealType mealType,
            int calories,
            int protein,
            int carbs,
            int fat,
            LocalDateTime eatenAt,
            String notes
    ) {
        MealEntry meal = new MealEntry();
        meal.setFoodName(foodName);
        meal.setMealType(mealType);
        meal.setCalories(calories);
        meal.setProteinGrams(protein);
        meal.setCarbsGrams(carbs);
        meal.setFatGrams(fat);
        meal.setEatenAt(eatenAt);
        meal.setNotes(notes);
        return meal;
    }

    private ProgressEntry buildProgress(
            ProgressMetricType type,
            BigDecimal value,
            String unit,
            LocalDateTime recordedAt,
            String notes
    ) {
        ProgressEntry entry = new ProgressEntry();
        entry.setMetricType(type);
        entry.setValue(value);
        entry.setUnit(unit);
        entry.setRecordedAt(recordedAt);
        entry.setNotes(notes);
        return entry;
    }

    private UserProfile getProfileEntity() {
        return userProfileRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("No existe perfil configurado."));
    }

    private long sumMinutesByCategory(List<TimeBlock> blocks, BlockCategory category) {
        return blocks.stream()
                .filter(block -> block.getCategory() == category)
                .mapToLong(block -> Duration.between(block.getStartTime(), block.getEndTime()).toMinutes())
                .sum();
    }

    private String formatHours(long minutes) {
        return BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP) + " h";
    }

    private List<String> buildSuggestions(
            UserProfile profile,
            int consumedCalories,
            int consumedProtein,
            long gymSessions,
            long studyMinutes
    ) {
        List<String> suggestions = new ArrayList<>();

        if (consumedProtein < profile.getDailyProteinTarget()) {
            suggestions.add("Te faltan " + (profile.getDailyProteinTarget() - consumedProtein) + " g de proteina para tu objetivo diario.");
        }
        if (consumedCalories < profile.getDailyCalorieTarget()) {
            suggestions.add("Aun tienes margen de " + (profile.getDailyCalorieTarget() - consumedCalories) + " kcal para planificar la siguiente comida.");
        }
        if (gymSessions < profile.getWeeklyWorkoutGoal()) {
            suggestions.add("Llevas " + gymSessions + " sesiones de gym; tu meta semanal es " + profile.getWeeklyWorkoutGoal() + ".");
        }
        if (studyMinutes < profile.getWeeklyStudyGoalHours() * 60L) {
            suggestions.add("Tus bloques de estudio aun no cubren la meta semanal de " + profile.getWeeklyStudyGoalHours() + " horas.");
        }

        if (suggestions.isEmpty()) {
            suggestions.add("Vas cumpliendo bien tu plan. Mantiene el ritmo y registra mas datos para afinar recomendaciones.");
        }

        return suggestions;
    }

    private ProfileResponse mapProfile(UserProfile profile) {
        return new ProfileResponse(
                profile.getId(),
                profile.getFullName(),
                profile.getWakeUpTime(),
                profile.getSleepTime(),
                profile.getDailyCalorieTarget(),
                profile.getDailyProteinTarget(),
                profile.getWeeklyWorkoutGoal(),
                profile.getWeeklyStudyGoalHours()
        );
    }

    private TimeBlockResponse mapTimeBlock(TimeBlock block) {
        return new TimeBlockResponse(
                block.getId(),
                block.getTitle(),
                block.getCategory(),
                block.getDayOfWeek(),
                block.getStartTime(),
                block.getEndTime(),
                block.getLocation(),
                block.getNotes()
        );
    }

    private MealEntryResponse mapMeal(MealEntry meal) {
        return new MealEntryResponse(
                meal.getId(),
                meal.getFoodName(),
                meal.getMealType(),
                meal.getCalories(),
                meal.getProteinGrams(),
                meal.getCarbsGrams(),
                meal.getFatGrams(),
                meal.getEatenAt(),
                meal.getNotes()
        );
    }

    private ProgressEntryResponse mapProgress(ProgressEntry entry) {
        return new ProgressEntryResponse(
                entry.getId(),
                entry.getMetricType(),
                entry.getValue(),
                entry.getUnit(),
                entry.getRecordedAt(),
                entry.getNotes()
        );
    }
}
