import { useEffect, useState } from 'react';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8081/api';

const mockOverview = {
  profile: {
    id: 1,
    fullName: 'Diego',
    wakeUpTime: '06:30:00',
    sleepTime: '23:15:00',
    dailyCalorieTarget: 2400,
    dailyProteinTarget: 170,
    weeklyWorkoutGoal: 4,
    weeklyStudyGoalHours: 18
  },
  cards: [
    { title: 'Hora de despertar', value: '06:30', detail: 'objetivo diario' },
    { title: 'Clases + estudio', value: '18.0 h', detail: 'plan semanal' },
    { title: 'Sesiones de gym', value: '4', detail: 'meta semanal' },
    { title: 'Peso actual', value: '78.4 kg', detail: 'ultimo registro' }
  ],
  todaySummary: {
    consumedCalories: 1570,
    calorieTarget: 2400,
    consumedProtein: 115,
    proteinTarget: 170,
    studyMinutes: 1080,
    workoutMinutes: 150
  },
  upcomingBlocks: [
    { id: 1, title: 'Clases de universidad', category: 'CLASS', dayOfWeek: 'MONDAY', startTime: '08:30:00', endTime: '12:30:00', location: 'Campus', notes: 'Bloque principal' },
    { id: 2, title: 'Gym fuerza', category: 'GYM', dayOfWeek: 'MONDAY', startTime: '18:00:00', endTime: '19:15:00', location: 'Gym', notes: 'Pierna y core' },
    { id: 3, title: 'Estudio guiado', category: 'STUDY', dayOfWeek: 'TUESDAY', startTime: '16:00:00', endTime: '18:00:00', location: 'Biblioteca', notes: 'Repaso de contenidos' }
  ],
  recentMeals: [
    { id: 1, foodName: 'Avena con yogur y platano', mealType: 'BREAKFAST', calories: 520, proteinGrams: 28, carbsGrams: 74, fatGrams: 12, eatenAt: '2026-05-19T08:15:00', notes: 'Antes de salir' },
    { id: 2, foodName: 'Pollo con arroz y ensalada', mealType: 'LUNCH', calories: 740, proteinGrams: 55, carbsGrams: 78, fatGrams: 20, eatenAt: '2026-05-19T13:40:00', notes: 'Almuerzo principal' }
  ],
  recentProgress: [
    { id: 1, metricType: 'WEIGHT', value: 78.4, unit: 'kg', recordedAt: '2026-05-18T09:00:00', notes: 'Peso semanal' },
    { id: 2, metricType: 'SLEEP_HOURS', value: 7.5, unit: 'horas', recordedAt: '2026-05-18T23:00:00', notes: 'Buen descanso' }
  ],
  suggestions: [
    'Te faltan 55 g de proteina para tu objetivo diario.',
    'Aun tienes margen de 830 kcal para planificar la siguiente comida.'
  ]
};

const mockTimeBlocks = [
  { id: 1, title: 'Clases de universidad', category: 'CLASS', dayOfWeek: 'MONDAY', startTime: '08:30:00', endTime: '12:30:00', location: 'Campus', notes: 'Bloque principal' },
  { id: 2, title: 'Gym fuerza', category: 'GYM', dayOfWeek: 'MONDAY', startTime: '18:00:00', endTime: '19:15:00', location: 'Gym', notes: 'Pierna y core' },
  { id: 3, title: 'Estudio guiado', category: 'STUDY', dayOfWeek: 'TUESDAY', startTime: '16:00:00', endTime: '18:00:00', location: 'Biblioteca', notes: 'Repaso de contenidos' }
];

const mockMeals = [
  { id: 1, foodName: 'Avena con yogur y platano', mealType: 'BREAKFAST', calories: 520, proteinGrams: 28, carbsGrams: 74, fatGrams: 12, eatenAt: '2026-05-19T08:15:00', notes: 'Antes de salir' },
  { id: 2, foodName: 'Pollo con arroz y ensalada', mealType: 'LUNCH', calories: 740, proteinGrams: 55, carbsGrams: 78, fatGrams: 20, eatenAt: '2026-05-19T13:40:00', notes: 'Almuerzo principal' }
];

const mockProgress = [
  { id: 1, metricType: 'WEIGHT', value: 78.4, unit: 'kg', recordedAt: '2026-05-18T09:00:00', notes: 'Peso semanal' },
  { id: 2, metricType: 'SLEEP_HOURS', value: 7.5, unit: 'horas', recordedAt: '2026-05-18T23:00:00', notes: 'Buen descanso' }
];

const initialProfileForm = {
  fullName: 'Diego',
  wakeUpTime: '06:30',
  sleepTime: '23:15',
  dailyCalorieTarget: 2400,
  dailyProteinTarget: 170,
  weeklyWorkoutGoal: 4,
  weeklyStudyGoalHours: 18
};

const initialBlockForm = {
  title: '',
  category: 'CLASS',
  dayOfWeek: 'MONDAY',
  startTime: '08:00',
  endTime: '09:30',
  location: '',
  notes: ''
};

const initialMealForm = {
  foodName: '',
  mealType: 'LUNCH',
  calories: 600,
  proteinGrams: 30,
  carbsGrams: 60,
  fatGrams: 18,
  eatenAt: getNowInputValue(),
  notes: ''
};

const initialProgressForm = {
  metricType: 'WEIGHT',
  value: '78.0',
  unit: 'kg',
  recordedAt: getNowInputValue(),
  notes: ''
};

function App() {
  const [backendAvailable, setBackendAvailable] = useState(false);
  const [loading, setLoading] = useState(true);
  const [overview, setOverview] = useState(mockOverview);
  const [timeBlocks, setTimeBlocks] = useState(mockTimeBlocks);
  const [meals, setMeals] = useState(mockMeals);
  const [progressEntries, setProgressEntries] = useState(mockProgress);
  const [activeView, setActiveView] = useState('dashboard');
  const [message, setMessage] = useState('');
  const [profileForm, setProfileForm] = useState(initialProfileForm);
  const [blockForm, setBlockForm] = useState(initialBlockForm);
  const [mealForm, setMealForm] = useState(initialMealForm);
  const [progressForm, setProgressForm] = useState(initialProgressForm);

  useEffect(() => {
    loadData();
  }, []);

  async function loadData() {
    setLoading(true);

    try {
      const [overviewResponse, blocksResponse, mealsResponse, progressResponse] = await Promise.all([
        fetch(`${API_URL}/overview`),
        fetch(`${API_URL}/time-blocks`),
        fetch(`${API_URL}/meals`),
        fetch(`${API_URL}/progress`)
      ]);

      if (!overviewResponse.ok || !blocksResponse.ok || !mealsResponse.ok || !progressResponse.ok) {
        throw new Error('backend unavailable');
      }

      const [overviewPayload, blocksPayload, mealsPayload, progressPayload] = await Promise.all([
        overviewResponse.json(),
        blocksResponse.json(),
        mealsResponse.json(),
        progressResponse.json()
      ]);

      setOverview(overviewPayload);
      setTimeBlocks(blocksPayload);
      setMeals(mealsPayload);
      setProgressEntries(progressPayload);
      setProfileForm(normalizeProfile(overviewPayload.profile));
      setBackendAvailable(true);
      setMessage('');
    } catch (error) {
      setOverview(mockOverview);
      setTimeBlocks(mockTimeBlocks);
      setMeals(mockMeals);
      setProgressEntries(mockProgress);
      setProfileForm(normalizeProfile(mockOverview.profile));
      setBackendAvailable(false);
      setMessage('Trabajando en modo demo local. Cuando levantes PostgreSQL y el backend, la app usara datos reales.');
    } finally {
      setLoading(false);
    }
  }

  async function handleProfileSubmit(event) {
    event.preventDefault();

    if (!backendAvailable) {
      setOverview((current) => ({ ...current, profile: toProfilePayload(profileForm) }));
      setMessage('Perfil actualizado en modo demo.');
      return;
    }

    const response = await fetch(`${API_URL}/profile`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(toProfilePayload(profileForm))
    });

    if (!response.ok) {
      setMessage('No fue posible guardar el perfil.');
      return;
    }

    await loadData();
    setMessage('Perfil actualizado correctamente.');
  }

  async function handleTimeBlockSubmit(event) {
    event.preventDefault();

    if (!backendAvailable) {
      const newBlock = {
        id: Date.now(),
        ...blockForm,
        startTime: `${blockForm.startTime}:00`,
        endTime: `${blockForm.endTime}:00`
      };
      setTimeBlocks((current) => [...current, newBlock]);
      setBlockForm(initialBlockForm);
      setMessage('Bloque agregado en modo demo.');
      return;
    }

    const response = await fetch(`${API_URL}/time-blocks`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        ...blockForm,
        startTime: `${blockForm.startTime}:00`,
        endTime: `${blockForm.endTime}:00`
      })
    });

    if (!response.ok) {
      setMessage('No fue posible crear el bloque.');
      return;
    }

    setBlockForm(initialBlockForm);
    await loadData();
    setMessage('Bloque creado correctamente.');
  }

  async function handleMealSubmit(event) {
    event.preventDefault();

    if (!backendAvailable) {
      const newMeal = {
        id: Date.now(),
        ...mealForm,
        eatenAt: formatDateTimeForApi(mealForm.eatenAt)
      };
      setMeals((current) => [newMeal, ...current]);
      setMealForm({ ...initialMealForm, eatenAt: getNowInputValue() });
      setMessage('Comida registrada en modo demo.');
      return;
    }

    const response = await fetch(`${API_URL}/meals`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        ...mealForm,
        calories: Number(mealForm.calories),
        proteinGrams: Number(mealForm.proteinGrams),
        carbsGrams: Number(mealForm.carbsGrams),
        fatGrams: Number(mealForm.fatGrams),
        eatenAt: formatDateTimeForApi(mealForm.eatenAt)
      })
    });

    if (!response.ok) {
      setMessage('No fue posible guardar la comida.');
      return;
    }

    setMealForm({ ...initialMealForm, eatenAt: getNowInputValue() });
    await loadData();
    setMessage('Comida registrada correctamente.');
  }

  async function handleProgressSubmit(event) {
    event.preventDefault();

    if (!backendAvailable) {
      const newEntry = {
        id: Date.now(),
        ...progressForm,
        recordedAt: formatDateTimeForApi(progressForm.recordedAt)
      };
      setProgressEntries((current) => [newEntry, ...current]);
      setProgressForm({ ...initialProgressForm, recordedAt: getNowInputValue() });
      setMessage('Progreso registrado en modo demo.');
      return;
    }

    const response = await fetch(`${API_URL}/progress`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        ...progressForm,
        value: Number(progressForm.value),
        recordedAt: formatDateTimeForApi(progressForm.recordedAt)
      })
    });

    if (!response.ok) {
      setMessage('No fue posible guardar el progreso.');
      return;
    }

    setProgressForm({ ...initialProgressForm, recordedAt: getNowInputValue() });
    await loadData();
    setMessage('Progreso registrado correctamente.');
  }

  async function handleDelete(resource, id, demoSetter, successMessage) {
    if (!backendAvailable) {
      demoSetter((current) => current.filter((item) => item.id !== id));
      setMessage(`${successMessage} en modo demo.`);
      return;
    }

    const response = await fetch(`${API_URL}/${resource}/${id}`, { method: 'DELETE' });

    if (!response.ok) {
      setMessage('No fue posible eliminar el registro.');
      return;
    }

    await loadData();
    setMessage(successMessage);
  }

  return (
    <div className="page-shell">
      <header className="hero">
        <div className="hero-copy">
          <p className="eyebrow">MyTime</p>
          <h1>Organiza tus clases, gym, descanso y nutricion en un solo lugar.</h1>
          <p className="hero-text">
            Una base escalable para que puedas planificar tu semana, registrar lo que comes y ver tu progreso con datos claros.
          </p>
          <div className="hero-actions">
            <span className="status-pill">{backendAvailable ? 'Backend conectado' : 'Modo demo'}</span>
            <span className="status-pill soft">PostgreSQL + Spring Boot + React</span>
          </div>
        </div>

        <div className="hero-focus">
          <div className="focus-card sunrise">
            <span>Despertar objetivo</span>
            <strong>{formatClock(overview.profile.wakeUpTime)}</strong>
            <small>Tu dia parte con una hora clara.</small>
          </div>
          <div className="focus-grid">
            {overview.cards.map((card) => (
              <article key={card.title} className="metric-card">
                <span>{card.title}</span>
                <strong>{card.value}</strong>
                <small>{card.detail}</small>
              </article>
            ))}
          </div>
        </div>
      </header>

      <main className="workspace">
        <section className="tab-row">
          {[
            ['dashboard', 'Dashboard'],
            ['schedule', 'Horarios'],
            ['nutrition', 'Nutricion'],
            ['progress', 'Progreso'],
            ['profile', 'Perfil']
          ].map(([key, label]) => (
            <button
              key={key}
              className={activeView === key ? 'tab-button active' : 'tab-button'}
              onClick={() => setActiveView(key)}
              type="button"
            >
              {label}
            </button>
          ))}
        </section>

        {message ? <p className="feedback-banner">{message}</p> : null}

        {loading ? <p className="loading-copy">Cargando tu espacio personal...</p> : null}

        {!loading && activeView === 'dashboard' ? (
          <div className="dashboard-grid">
            <section className="panel wide">
              <div className="section-heading">
                <p className="eyebrow">Hoy</p>
                <h2>Resumen de tu jornada</h2>
              </div>
              <div className="summary-grid">
                <article className="summary-card">
                  <span>Calorias</span>
                  <strong>{overview.todaySummary.consumedCalories} / {overview.todaySummary.calorieTarget}</strong>
                  <small>{overview.todaySummary.calorieTarget - overview.todaySummary.consumedCalories} kcal restantes</small>
                </article>
                <article className="summary-card">
                  <span>Proteina</span>
                  <strong>{overview.todaySummary.consumedProtein} / {overview.todaySummary.proteinTarget} g</strong>
                  <small>{overview.todaySummary.proteinTarget - overview.todaySummary.consumedProtein} g para la meta</small>
                </article>
                <article className="summary-card">
                  <span>Estudio semanal</span>
                  <strong>{minutesToHours(overview.todaySummary.studyMinutes)}</strong>
                  <small>Horas registradas en bloques</small>
                </article>
                <article className="summary-card">
                  <span>Entrenamiento semanal</span>
                  <strong>{minutesToHours(overview.todaySummary.workoutMinutes)}</strong>
                  <small>Minutos de gym planificados</small>
                </article>
              </div>
            </section>

            <section className="panel">
              <div className="section-heading">
                <p className="eyebrow">Ideas</p>
                <h2>Siguientes ajustes</h2>
              </div>
              <div className="list-stack">
                {overview.suggestions.map((suggestion) => (
                  <article key={suggestion} className="insight-card">
                    <span className="dot" />
                    <p>{suggestion}</p>
                  </article>
                ))}
              </div>
            </section>

            <section className="panel">
              <div className="section-heading">
                <p className="eyebrow">Agenda</p>
                <h2>Bloques proximos</h2>
              </div>
              <div className="list-stack">
                {overview.upcomingBlocks.map((block) => (
                  <article key={block.id} className="timeline-card">
                    <div>
                      <strong>{block.title}</strong>
                      <p>{translateDay(block.dayOfWeek)} · {formatClock(block.startTime)} - {formatClock(block.endTime)}</p>
                    </div>
                    <span className={`category-tag ${block.category.toLowerCase()}`}>{translateCategory(block.category)}</span>
                  </article>
                ))}
              </div>
            </section>

            <section className="panel">
              <div className="section-heading">
                <p className="eyebrow">Comidas</p>
                <h2>Ultimos registros</h2>
              </div>
              <div className="list-stack">
                {overview.recentMeals.map((meal) => (
                  <article key={meal.id} className="nutrition-card">
                    <strong>{meal.foodName}</strong>
                    <p>{translateMealType(meal.mealType)} · {meal.calories} kcal · {meal.proteinGrams} g proteina</p>
                  </article>
                ))}
              </div>
            </section>
          </div>
        ) : null}

        {!loading && activeView === 'schedule' ? (
          <div className="content-grid">
            <section className="panel">
              <div className="section-heading">
                <p className="eyebrow">Semana</p>
                <h2>Tus bloques de tiempo</h2>
              </div>
              <div className="list-stack">
                {timeBlocks.map((block) => (
                  <article key={block.id} className="timeline-card">
                    <div>
                      <strong>{block.title}</strong>
                      <p>{translateDay(block.dayOfWeek)} · {formatClock(block.startTime)} - {formatClock(block.endTime)}</p>
                      <small>{block.location || 'Sin ubicacion'}{block.notes ? ` · ${block.notes}` : ''}</small>
                    </div>
                    <div className="card-actions">
                      <span className={`category-tag ${block.category.toLowerCase()}`}>{translateCategory(block.category)}</span>
                      <button
                        className="ghost-button danger"
                        type="button"
                        onClick={() => handleDelete('time-blocks', block.id, setTimeBlocks, 'Bloque eliminado correctamente.')}
                      >
                        Eliminar
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            </section>

            <section className="panel">
              <div className="section-heading">
                <p className="eyebrow">Nuevo bloque</p>
                <h2>Agrega clases, gym o estudio</h2>
              </div>
              <form className="form-grid" onSubmit={handleTimeBlockSubmit}>
                <label>
                  Titulo
                  <input value={blockForm.title} onChange={(event) => setBlockForm({ ...blockForm, title: event.target.value })} required />
                </label>
                <label>
                  Categoria
                  <select value={blockForm.category} onChange={(event) => setBlockForm({ ...blockForm, category: event.target.value })}>
                    {['WAKE_UP', 'CLASS', 'STUDY', 'GYM', 'MEAL', 'DEEP_WORK', 'REST', 'SLEEP'].map((option) => (
                      <option key={option} value={option}>{translateCategory(option)}</option>
                    ))}
                  </select>
                </label>
                <label>
                  Dia
                  <select value={blockForm.dayOfWeek} onChange={(event) => setBlockForm({ ...blockForm, dayOfWeek: event.target.value })}>
                    {['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'].map((option) => (
                      <option key={option} value={option}>{translateDay(option)}</option>
                    ))}
                  </select>
                </label>
                <label>
                  Inicio
                  <input type="time" value={blockForm.startTime} onChange={(event) => setBlockForm({ ...blockForm, startTime: event.target.value })} required />
                </label>
                <label>
                  Fin
                  <input type="time" value={blockForm.endTime} onChange={(event) => setBlockForm({ ...blockForm, endTime: event.target.value })} required />
                </label>
                <label>
                  Ubicacion
                  <input value={blockForm.location} onChange={(event) => setBlockForm({ ...blockForm, location: event.target.value })} />
                </label>
                <label className="full-span">
                  Notas
                  <textarea rows="4" value={blockForm.notes} onChange={(event) => setBlockForm({ ...blockForm, notes: event.target.value })} />
                </label>
                <button className="primary-button" type="submit">Guardar bloque</button>
              </form>
            </section>
          </div>
        ) : null}

        {!loading && activeView === 'nutrition' ? (
          <div className="content-grid">
            <section className="panel">
              <div className="section-heading">
                <p className="eyebrow">Alimentos</p>
                <h2>Registro nutricional</h2>
              </div>
              <div className="list-stack">
                {meals.map((meal) => (
                  <article key={meal.id} className="nutrition-card">
                    <div className="nutrition-head">
                      <strong>{meal.foodName}</strong>
                      <span>{translateMealType(meal.mealType)}</span>
                    </div>
                    <p>{meal.calories} kcal · P {meal.proteinGrams} g · C {meal.carbsGrams} g · G {meal.fatGrams} g</p>
                    <small>{formatDateTime(meal.eatenAt)}{meal.notes ? ` · ${meal.notes}` : ''}</small>
                    <div className="inline-actions">
                      <button
                        className="ghost-button danger"
                        type="button"
                        onClick={() => handleDelete('meals', meal.id, setMeals, 'Comida eliminada correctamente.')}
                      >
                        Eliminar
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            </section>

            <section className="panel">
              <div className="section-heading">
                <p className="eyebrow">Nueva comida</p>
                <h2>Ingresa calorias y macros</h2>
              </div>
              <form className="form-grid" onSubmit={handleMealSubmit}>
                <label>
                  Alimento
                  <input value={mealForm.foodName} onChange={(event) => setMealForm({ ...mealForm, foodName: event.target.value })} required />
                </label>
                <label>
                  Tipo
                  <select value={mealForm.mealType} onChange={(event) => setMealForm({ ...mealForm, mealType: event.target.value })}>
                    {['BREAKFAST', 'LUNCH', 'DINNER', 'SNACK', 'PRE_WORKOUT', 'POST_WORKOUT'].map((option) => (
                      <option key={option} value={option}>{translateMealType(option)}</option>
                    ))}
                  </select>
                </label>
                <label>
                  Calorias
                  <input type="number" min="0" value={mealForm.calories} onChange={(event) => setMealForm({ ...mealForm, calories: Number(event.target.value) })} required />
                </label>
                <label>
                  Proteina
                  <input type="number" min="0" value={mealForm.proteinGrams} onChange={(event) => setMealForm({ ...mealForm, proteinGrams: Number(event.target.value) })} required />
                </label>
                <label>
                  Carbohidratos
                  <input type="number" min="0" value={mealForm.carbsGrams} onChange={(event) => setMealForm({ ...mealForm, carbsGrams: Number(event.target.value) })} required />
                </label>
                <label>
                  Grasas
                  <input type="number" min="0" value={mealForm.fatGrams} onChange={(event) => setMealForm({ ...mealForm, fatGrams: Number(event.target.value) })} required />
                </label>
                <label>
                  Fecha y hora
                  <input type="datetime-local" value={mealForm.eatenAt} onChange={(event) => setMealForm({ ...mealForm, eatenAt: event.target.value })} required />
                </label>
                <label className="full-span">
                  Notas
                  <textarea rows="4" value={mealForm.notes} onChange={(event) => setMealForm({ ...mealForm, notes: event.target.value })} />
                </label>
                <button className="primary-button" type="submit">Guardar comida</button>
              </form>
            </section>
          </div>
        ) : null}

        {!loading && activeView === 'progress' ? (
          <div className="content-grid">
            <section className="panel">
              <div className="section-heading">
                <p className="eyebrow">Seguimiento</p>
                <h2>Tu progreso reciente</h2>
              </div>
              <div className="list-stack">
                {progressEntries.map((entry) => (
                  <article key={entry.id} className="progress-card">
                    <strong>{translateMetric(entry.metricType)}</strong>
                    <p>{entry.value} {entry.unit}</p>
                    <small>{formatDateTime(entry.recordedAt)}{entry.notes ? ` · ${entry.notes}` : ''}</small>
                    <div className="inline-actions">
                      <button
                        className="ghost-button danger"
                        type="button"
                        onClick={() => handleDelete('progress', entry.id, setProgressEntries, 'Registro eliminado correctamente.')}
                      >
                        Eliminar
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            </section>

            <section className="panel">
              <div className="section-heading">
                <p className="eyebrow">Nuevo dato</p>
                <h2>Registra cambios y habitos</h2>
              </div>
              <form className="form-grid" onSubmit={handleProgressSubmit}>
                <label>
                  Tipo de progreso
                  <select value={progressForm.metricType} onChange={(event) => setProgressForm({ ...progressForm, metricType: event.target.value })}>
                    {['WEIGHT', 'SLEEP_HOURS', 'WATER_LITERS', 'WORKOUT_MINUTES', 'STUDY_HOURS'].map((option) => (
                      <option key={option} value={option}>{translateMetric(option)}</option>
                    ))}
                  </select>
                </label>
                <label>
                  Valor
                  <input type="number" step="0.1" value={progressForm.value} onChange={(event) => setProgressForm({ ...progressForm, value: event.target.value })} required />
                </label>
                <label>
                  Unidad
                  <input value={progressForm.unit} onChange={(event) => setProgressForm({ ...progressForm, unit: event.target.value })} required />
                </label>
                <label>
                  Fecha y hora
                  <input type="datetime-local" value={progressForm.recordedAt} onChange={(event) => setProgressForm({ ...progressForm, recordedAt: event.target.value })} required />
                </label>
                <label className="full-span">
                  Notas
                  <textarea rows="4" value={progressForm.notes} onChange={(event) => setProgressForm({ ...progressForm, notes: event.target.value })} />
                </label>
                <button className="primary-button" type="submit">Guardar progreso</button>
              </form>
            </section>
          </div>
        ) : null}

        {!loading && activeView === 'profile' ? (
          <div className="content-grid">
            <section className="panel">
              <div className="section-heading">
                <p className="eyebrow">Perfil</p>
                <h2>Configura tus metas base</h2>
              </div>
              <form className="form-grid" onSubmit={handleProfileSubmit}>
                <label>
                  Nombre
                  <input value={profileForm.fullName} onChange={(event) => setProfileForm({ ...profileForm, fullName: event.target.value })} required />
                </label>
                <label>
                  Hora de despertar
                  <input type="time" value={profileForm.wakeUpTime} onChange={(event) => setProfileForm({ ...profileForm, wakeUpTime: event.target.value })} required />
                </label>
                <label>
                  Hora de dormir
                  <input type="time" value={profileForm.sleepTime} onChange={(event) => setProfileForm({ ...profileForm, sleepTime: event.target.value })} required />
                </label>
                <label>
                  Calorias objetivo
                  <input type="number" min="1" value={profileForm.dailyCalorieTarget} onChange={(event) => setProfileForm({ ...profileForm, dailyCalorieTarget: Number(event.target.value) })} required />
                </label>
                <label>
                  Proteina objetivo
                  <input type="number" min="1" value={profileForm.dailyProteinTarget} onChange={(event) => setProfileForm({ ...profileForm, dailyProteinTarget: Number(event.target.value) })} required />
                </label>
                <label>
                  Sesiones de gym
                  <input type="number" min="1" value={profileForm.weeklyWorkoutGoal} onChange={(event) => setProfileForm({ ...profileForm, weeklyWorkoutGoal: Number(event.target.value) })} required />
                </label>
                <label>
                  Horas de estudio semanales
                  <input type="number" min="1" value={profileForm.weeklyStudyGoalHours} onChange={(event) => setProfileForm({ ...profileForm, weeklyStudyGoalHours: Number(event.target.value) })} required />
                </label>
                <button className="primary-button" type="submit">Guardar perfil</button>
              </form>
            </section>

            <section className="panel panel-accent">
              <div className="section-heading">
                <p className="eyebrow">Vision</p>
                <h2>Como seguir escalando</h2>
              </div>
              <div className="list-stack">
                <article className="insight-card"><span className="dot" /><p>Agregar autenticacion para usuarios multiples y metas individuales.</p></article>
                <article className="insight-card"><span className="dot" /><p>Conectar un catalogo de alimentos para autocompletar calorias y macros.</p></article>
                <article className="insight-card"><span className="dot" /><p>Incorporar alertas, recordatorios y recomendaciones segun tus habitos.</p></article>
              </div>
            </section>
          </div>
        ) : null}
      </main>
    </div>
  );
}

function normalizeProfile(profile) {
  return {
    ...profile,
    wakeUpTime: formatClock(profile.wakeUpTime),
    sleepTime: formatClock(profile.sleepTime)
  };
}

function toProfilePayload(profile) {
  return {
    ...profile,
    wakeUpTime: `${profile.wakeUpTime}:00`,
    sleepTime: `${profile.sleepTime}:00`
  };
}

function getNowInputValue() {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  const hours = String(now.getHours()).padStart(2, '0');
  const minutes = String(now.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day}T${hours}:${minutes}`;
}

function formatDateTimeForApi(value) {
  return `${value}:00`;
}

function formatClock(value) {
  if (!value) {
    return '--:--';
  }

  return value.slice(0, 5);
}

function minutesToHours(minutes) {
  return `${(minutes / 60).toFixed(1)} h`;
}

function formatDateTime(value) {
  return new Date(value).toLocaleString('es-CL', {
    dateStyle: 'short',
    timeStyle: 'short'
  });
}

function translateDay(value) {
  return {
    MONDAY: 'Lunes',
    TUESDAY: 'Martes',
    WEDNESDAY: 'Miercoles',
    THURSDAY: 'Jueves',
    FRIDAY: 'Viernes',
    SATURDAY: 'Sabado',
    SUNDAY: 'Domingo'
  }[value] || value;
}

function translateCategory(value) {
  return {
    WAKE_UP: 'Despertar',
    CLASS: 'Clases',
    STUDY: 'Estudio',
    GYM: 'Gym',
    MEAL: 'Comida',
    DEEP_WORK: 'Trabajo profundo',
    REST: 'Descanso',
    SLEEP: 'Sueno'
  }[value] || value;
}

function translateMealType(value) {
  return {
    BREAKFAST: 'Desayuno',
    LUNCH: 'Almuerzo',
    DINNER: 'Cena',
    SNACK: 'Snack',
    PRE_WORKOUT: 'Pre entreno',
    POST_WORKOUT: 'Post entreno'
  }[value] || value;
}

function translateMetric(value) {
  return {
    WEIGHT: 'Peso',
    SLEEP_HOURS: 'Horas de sueno',
    WATER_LITERS: 'Agua',
    WORKOUT_MINUTES: 'Minutos de entrenamiento',
    STUDY_HOURS: 'Horas de estudio'
  }[value] || value;
}

export default App;
